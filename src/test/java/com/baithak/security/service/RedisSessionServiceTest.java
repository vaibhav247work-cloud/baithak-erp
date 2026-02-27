package com.baithak.security.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for RedisSessionService — create, refresh, logout, concurrent
 * eviction.
 */
@ExtendWith(MockitoExtension.class)
class RedisSessionServiceTest {

    @Mock
    private RedisTemplate<String, String> redisTemplate;
    @Mock
    private TenantTokenConfigService tenantTokenConfigService;
    @Mock
    private HashOperations<String, Object, Object> hashOperations;
    @Mock
    private ValueOperations<String, String> valueOperations;
    @Mock
    private SetOperations<String, String> setOperations;

    @InjectMocks
    private RedisSessionService redisSessionService;

    @Nested
    @DisplayName("createSession")
    class CreateSessionTests {

        @SuppressWarnings("null")
        @Test
        @DisplayName("creates session and returns refresh token")
        void createSession_success() {
            when(tenantTokenConfigService.getMaxConcurrentSessions("t1")).thenReturn(10);
            when(tenantTokenConfigService.getRefreshTokenExpiryMinutes("t1")).thenReturn(10080L);
            when(redisTemplate.opsForSet()).thenReturn(java.util.Objects.requireNonNull(setOperations));
            when(redisTemplate.opsForHash()).thenReturn(java.util.Objects.requireNonNull(hashOperations));
            when(redisTemplate.opsForValue()).thenReturn(java.util.Objects.requireNonNull(valueOperations));
            when(java.util.Objects.requireNonNull(setOperations).members(anyString()))
                    .thenReturn(Collections.emptySet());

            RedisSessionService.SessionCreateResult result = redisSessionService.createSession("t1", 1, "127.0.0.1");

            assertNotNull(result);
            assertNotNull(result.sessionId());
            assertNotNull(result.refreshToken());
            assertEquals(64, result.refreshToken().length());
            assertEquals(10080L, result.refreshExpiryMinutes());

            // Verify session hash stored
            verify(hashOperations).putAll(contains("session:"), anyMap());
            // Verify token lookup stored
            verify(valueOperations).set(contains("baithak:token:"), anyString(), any(java.time.Duration.class));
            // Verify session added to index
            verify(setOperations).add(contains(":sessions"), anyString());
        }

        @SuppressWarnings("null")
        @Test
        @DisplayName("evicts oldest session when at limit")
        void createSession_evictsOldest() {
            when(tenantTokenConfigService.getMaxConcurrentSessions("t1")).thenReturn(1);
            when(tenantTokenConfigService.getRefreshTokenExpiryMinutes("t1")).thenReturn(10080L);
            when(redisTemplate.opsForSet()).thenReturn(setOperations);
            when(redisTemplate.opsForHash()).thenReturn(hashOperations);
            when(redisTemplate.opsForValue()).thenReturn(valueOperations);

            // Two existing sessions (limit is 1, need to evict oldest)
            Set<String> existingSessions = new HashSet<>(Set.of("old-session-1", "newer-session-2"));
            when(setOperations.members(anyString())).thenReturn(existingSessions);
            when(redisTemplate.hasKey(contains("old-session-1"))).thenReturn(true);
            when(redisTemplate.hasKey(contains("newer-session-2"))).thenReturn(true);

            // created_at for sorting (old-session-1 is older)
            when(hashOperations.get(contains("old-session-1"), eq("created_at")))
                    .thenReturn("2025-01-01T10:00:00");
            when(hashOperations.get(contains("newer-session-2"), eq("created_at")))
                    .thenReturn("2025-01-01T12:00:00");

            // Token hash for eviction cleanup (oldest should be evicted)
            when(hashOperations.get(contains("old-session-1"), eq("refresh_token_hash")))
                    .thenReturn("old-hash");

            RedisSessionService.SessionCreateResult result = redisSessionService.createSession("t1", 1, "127.0.0.1");

            assertNotNull(result);

            // Verify the old session was evicted
            verify(redisTemplate).delete(contains("old-session-1"));
            verify(redisTemplate).delete("baithak:token:old-hash");
        }
    }

    @Nested
    @DisplayName("refreshSession")
    class RefreshSessionTests {

        @SuppressWarnings("null")
        @Test
        @DisplayName("returns null for unknown token")
        void refreshSession_unknownToken() {
            when(redisTemplate.opsForValue()).thenReturn(valueOperations);
            when(valueOperations.get(anyString())).thenReturn(null);

            RedisSessionService.SessionRefreshResult result = redisSessionService.refreshSession("unknown-token", "t1");

            assertNull(result);
        }

        @SuppressWarnings("null")
        @Test
        @DisplayName("returns null for tenant mismatch")
        void refreshSession_tenantMismatch() {
            when(redisTemplate.opsForValue()).thenReturn(valueOperations);
            when(valueOperations.get(anyString())).thenReturn("other-tenant:1:session-1");

            RedisSessionService.SessionRefreshResult result = redisSessionService.refreshSession("some-token", "t1");

            assertNull(result);
        }

        @SuppressWarnings("null")
        @Test
        @DisplayName("returns null when session expired from Redis")
        void refreshSession_sessionExpired() {
            when(redisTemplate.opsForValue()).thenReturn(valueOperations);
            when(valueOperations.get(anyString())).thenReturn("t1:1:session-1");
            when(redisTemplate.opsForHash()).thenReturn(hashOperations);
            when(hashOperations.entries(anyString())).thenReturn(Collections.emptyMap());

            RedisSessionService.SessionRefreshResult result = redisSessionService.refreshSession("some-token", "t1");

            assertNull(result);
            // Should clean up stale lookup
            verify(redisTemplate).delete(anyString());
        }
    }

    @Nested
    @DisplayName("logout")
    class LogoutTests {

        @SuppressWarnings("null")
        @Test
        @DisplayName("returns false for unknown token")
        void logout_unknownToken() {
            when(redisTemplate.opsForValue()).thenReturn(valueOperations);
            when(valueOperations.get(anyString())).thenReturn(null);

            boolean result = redisSessionService.logout("unknown-token", "t1");
            assertFalse(result);
        }

        @SuppressWarnings("null")
        @Test
        @DisplayName("returns false for tenant mismatch")
        void logout_tenantMismatch() {
            when(redisTemplate.opsForValue()).thenReturn(valueOperations);
            when(valueOperations.get(anyString())).thenReturn("other-tenant:1:session-1");

            boolean result = redisSessionService.logout("some-token", "t1");
            assertFalse(result);
        }

        @SuppressWarnings("null")
        @Test
        @DisplayName("deletes session, lookup, and removes from index")
        void logout_success() {
            when(redisTemplate.opsForValue()).thenReturn(valueOperations);
            when(redisTemplate.opsForSet()).thenReturn(setOperations);

            String lookupValue = "t1:1:session-1";
            when(valueOperations.get(anyString())).thenReturn(lookupValue);

            boolean result = redisSessionService.logout("real-token", "t1");
            assertTrue(result);

            // Should delete session hash, token lookup, and remove from index
            verify(redisTemplate, atLeast(2)).delete(anyString());
            verify(setOperations).remove(contains(":sessions"), eq("session-1"));
        }
    }
}
