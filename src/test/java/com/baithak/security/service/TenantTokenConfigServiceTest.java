package com.baithak.security.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TenantTokenConfigService.
 */
@ExtendWith(MockitoExtension.class)
class TenantTokenConfigServiceTest {

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private HashOperations<String, Object, Object> hashOperations;

    @InjectMocks
    private TenantTokenConfigService tenantTokenConfigService;

    @BeforeEach
    void setUp() throws Exception {
        // Set default values via reflection (normally done by @Value)
        setField("defaultAccessExpiryMinutes", 1440L);
        setField("defaultRefreshExpiryMinutes", 10080L);
        setField("defaultMaxConcurrentSessions", 10);
    }

    private void setField(String fieldName, Object value) throws Exception {
        Field field = TenantTokenConfigService.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(tenantTokenConfigService, value);
    }

    @Test
    @DisplayName("getAccessTokenExpiryMinutes: returns Redis value when present")
    void getAccessTokenExpiry_fromRedis() {
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);
        when(hashOperations.get("baithak:tenant1:config", "access_token_expiry_minutes"))
                .thenReturn("720");

        long result = tenantTokenConfigService.getAccessTokenExpiryMinutes("tenant1");
        assertEquals(720L, result);
    }

    @Test
    @DisplayName("getAccessTokenExpiryMinutes: returns default when Redis key missing")
    void getAccessTokenExpiry_defaultFallback() {
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);
        when(hashOperations.get("baithak:tenant1:config", "access_token_expiry_minutes"))
                .thenReturn(null);

        long result = tenantTokenConfigService.getAccessTokenExpiryMinutes("tenant1");
        assertEquals(1440L, result);
    }

    @Test
    @DisplayName("getRefreshTokenExpiryMinutes: returns Redis value when present")
    void getRefreshTokenExpiry_fromRedis() {
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);
        when(hashOperations.get("baithak:tenant1:config", "refresh_token_expiry_minutes"))
                .thenReturn("20160");

        long result = tenantTokenConfigService.getRefreshTokenExpiryMinutes("tenant1");
        assertEquals(20160L, result);
    }

    @Test
    @DisplayName("getRefreshTokenExpiryMinutes: returns default when Redis key missing")
    void getRefreshTokenExpiry_defaultFallback() {
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);
        when(hashOperations.get("baithak:tenant1:config", "refresh_token_expiry_minutes"))
                .thenReturn(null);

        long result = tenantTokenConfigService.getRefreshTokenExpiryMinutes("tenant1");
        assertEquals(10080L, result);
    }

    @Test
    @DisplayName("getMaxConcurrentSessions: returns Redis value when present")
    void getMaxConcurrentSessions_fromRedis() {
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);
        when(hashOperations.get("baithak:tenant1:config", "max_concurrent_sessions"))
                .thenReturn("5");

        int result = tenantTokenConfigService.getMaxConcurrentSessions("tenant1");
        assertEquals(5, result);
    }

    @Test
    @DisplayName("getMaxConcurrentSessions: returns default when Redis key missing")
    void getMaxConcurrentSessions_defaultFallback() {
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);
        when(hashOperations.get("baithak:tenant1:config", "max_concurrent_sessions"))
                .thenReturn(null);

        int result = tenantTokenConfigService.getMaxConcurrentSessions("tenant1");
        assertEquals(10, result);
    }

    @Test
    @DisplayName("getAccessTokenExpiryMinutes: returns default on Redis exception")
    void getAccessTokenExpiry_exceptionFallback() {
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);
        when(hashOperations.get("baithak:tenant1:config", "access_token_expiry_minutes"))
                .thenThrow(new RuntimeException("Redis connection failed"));

        long result = tenantTokenConfigService.getAccessTokenExpiryMinutes("tenant1");
        assertEquals(1440L, result);
    }

    @Test
    @DisplayName("config key uses correct tenant naming convention")
    void configKey_correctFormat() {
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);
        when(hashOperations.get("baithak:myTenant:config", "access_token_expiry_minutes"))
                .thenReturn("100");

        long result = tenantTokenConfigService.getAccessTokenExpiryMinutes("myTenant");
        assertEquals(100L, result);

        verify(hashOperations).get("baithak:myTenant:config", "access_token_expiry_minutes");
    }
}
