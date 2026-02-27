package com.baithak.security.service;

import com.baithak.common.util.TokenGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Manages user sessions in Redis.
 *
 * Key structure (follows Redis naming conventions):
 * baithak:{tenantId}:user:{userId}:session:{sessionId} — HASH (session data)
 * baithak:{tenantId}:user:{userId}:sessions — SET (session index)
 * baithak:token:{sha256(refreshToken)} — STRING (reverse lookup)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RedisSessionService {

    private final RedisTemplate<String, String> redisTemplate;
    private final TenantTokenConfigService tenantTokenConfigService;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    // ─── Key builders ──────────────────────────────────────────────────

    private String sessionKey(String tenantId, Integer userId, String sessionId) {
        return "baithak:" + tenantId + ":user:" + userId + ":session:" + sessionId;
    }

    private String sessionsIndexKey(String tenantId, Integer userId) {
        return "baithak:" + tenantId + ":user:" + userId + ":sessions";
    }

    private String tokenLookupKey(String tokenHash) {
        return "baithak:token:" + tokenHash;
    }

    // ─── Create session ────────────────────────────────────────────────

    /**
     * Create a new session in Redis. Evicts the oldest session if the
     * concurrent session limit is exceeded.
     *
     * @return the generated opaque refresh token (plaintext — only returned once)
     */
    public SessionCreateResult createSession(String tenantId, Integer userId, String ipAddress) {
        int maxSessions = tenantTokenConfigService.getMaxConcurrentSessions(tenantId);
        long refreshExpiryMinutes = tenantTokenConfigService.getRefreshTokenExpiryMinutes(tenantId);

        String indexKey = sessionsIndexKey(tenantId, userId);

        // Enforce concurrent session limit — evict oldest if needed
        enforceConcurrentLimit(tenantId, userId, indexKey, maxSessions);

        // Generate session ID and opaque refresh token
        String sessionId = UUID.randomUUID().toString();
        String refreshToken = TokenGenerator.generateAlphanumeric(64);
        String refreshTokenHash = TokenGenerator.sha256(refreshToken);

        String now = LocalDateTime.now().format(FORMATTER);
        Duration ttl = Duration.ofMinutes(refreshExpiryMinutes);

        // Store session hash
        String sessKey = sessionKey(tenantId, userId, sessionId);
        Map<String, String> sessionData = new LinkedHashMap<>();
        sessionData.put("refresh_token_hash", refreshTokenHash);
        sessionData.put("tenant_id", tenantId);
        sessionData.put("user_id", String.valueOf(userId));
        sessionData.put("status", "ACTIVE");
        sessionData.put("created_at", now);
        sessionData.put("last_activity_at", now);
        sessionData.put("ip_address", ipAddress != null ? ipAddress : "unknown");

        redisTemplate.opsForHash().putAll(Objects.requireNonNull(sessKey), sessionData);
        redisTemplate.expire(Objects.requireNonNull(sessKey), Objects.requireNonNull(ttl));

        // Store token reverse lookup
        String lookupKey = tokenLookupKey(refreshTokenHash);
        String lookupValue = tenantId + ":" + userId + ":" + sessionId;
        redisTemplate.opsForValue().set(Objects.requireNonNull(lookupKey), Objects.requireNonNull(lookupValue),
                Objects.requireNonNull(ttl));

        // Add session to user's session index
        redisTemplate.opsForSet().add(Objects.requireNonNull(indexKey), sessionId);
        // Index TTL should outlive individual sessions — set to max of current or new
        // session
        redisTemplate.expire(Objects.requireNonNull(indexKey), Objects.requireNonNull(ttl.plusHours(1)));

        log.info("Session created for user {} in tenant {}: sessionId={}", userId, tenantId, sessionId);

        return new SessionCreateResult(sessionId, refreshToken, refreshExpiryMinutes);
    }

    // ─── Validate & rotate (refresh) ───────────────────────────────────

    /**
     * Validate the refresh token, rotate it, and return a new one.
     *
     * @param refreshToken the opaque refresh token from the client
     * @param tenantId     the tenant from the X-Tenant-ID header
     * @return result with new refresh token + session metadata, or null if invalid
     */
    public SessionRefreshResult refreshSession(String refreshToken, String tenantId) {
        String tokenHash = TokenGenerator.sha256(refreshToken);
        String lookupKey = tokenLookupKey(tokenHash);

        // Step 1: Reverse lookup
        String lookupValue = redisTemplate.opsForValue().get(Objects.requireNonNull(lookupKey));
        if (lookupValue == null) {
            log.warn("Refresh token lookup not found (expired or invalid)");
            return null;
        }

        // Parse: tenantId:userId:sessionId
        String[] parts = lookupValue.split(":", 3);
        if (parts.length != 3) {
            log.error("Corrupt token lookup value: {}", lookupValue);
            return null;
        }

        String storedTenantId = parts[0];
        Integer userId = Integer.parseInt(parts[1]);
        String sessionId = parts[2];

        // Step 2: Tenant match
        if (!storedTenantId.equals(tenantId)) {
            log.warn("Tenant mismatch: token belongs to {} but request is for {}", storedTenantId, tenantId);
            return null;
        }

        // Step 3: Load session
        String sessKey = sessionKey(tenantId, userId, sessionId);
        Map<Object, Object> sessionData = redisTemplate.opsForHash().entries(Objects.requireNonNull(sessKey));
        if (sessionData.isEmpty()) {
            log.warn("Session not found in Redis: {}", sessKey);
            // Clean up stale lookup
            redisTemplate.delete(Objects.requireNonNull(lookupKey));
            return null;
        }

        // Step 4: Validate session
        String storedHash = (String) sessionData.get("refresh_token_hash");
        String status = (String) sessionData.get("status");

        if (!tokenHash.equals(storedHash)) {
            log.warn("Refresh token hash mismatch for session {}", sessionId);
            return null;
        }
        if (!"ACTIVE".equals(status)) {
            log.warn("Session {} is not active (status={})", sessionId, status);
            return null;
        }

        // Step 5: Rotate — generate new refresh token
        long refreshExpiryMinutes = tenantTokenConfigService.getRefreshTokenExpiryMinutes(tenantId);
        Duration ttl = Duration.ofMinutes(refreshExpiryMinutes);

        String newRefreshToken = TokenGenerator.generateAlphanumeric(64);
        String newTokenHash = TokenGenerator.sha256(newRefreshToken);

        // Update session hash
        redisTemplate.opsForHash().put(Objects.requireNonNull(sessKey), (Object) "refresh_token_hash",
                (Object) Objects.requireNonNull(newTokenHash));
        redisTemplate.opsForHash().put(Objects.requireNonNull(sessKey), (Object) "last_activity_at",
                (Object) Objects.requireNonNull(LocalDateTime.now().format(FORMATTER)));
        redisTemplate.expire(Objects.requireNonNull(sessKey), Objects.requireNonNull(ttl)); // Reset sliding window

        // Delete old token lookup, create new one
        redisTemplate.delete(Objects.requireNonNull(lookupKey));
        String newLookupKey = tokenLookupKey(newTokenHash);
        redisTemplate.opsForValue().set(Objects.requireNonNull(newLookupKey), Objects.requireNonNull(lookupValue),
                Objects.requireNonNull(ttl));

        // Refresh session index TTL
        String indexKey = sessionsIndexKey(tenantId, userId);
        redisTemplate.expire(Objects.requireNonNull(indexKey), Objects.requireNonNull(ttl.plusHours(1)));

        log.debug("Session rotated for user {} in tenant {}: sessionId={}", userId, tenantId, sessionId);

        return new SessionRefreshResult(userId, sessionId, newRefreshToken, refreshExpiryMinutes);
    }

    // ─── Logout (delete current session) ───────────────────────────────

    /**
     * Delete the session associated with the given refresh token.
     *
     * @return true if session was found and deleted
     */
    public boolean logout(String refreshToken, String tenantId) {
        String tokenHash = TokenGenerator.sha256(refreshToken);
        String lookupKey = tokenLookupKey(tokenHash);

        String lookupValue = redisTemplate.opsForValue().get(Objects.requireNonNull(lookupKey));
        if (lookupValue == null) {
            log.debug("Logout: token lookup not found (already expired or invalid)");
            return false;
        }

        String[] parts = lookupValue.split(":", 3);
        if (parts.length != 3) {
            redisTemplate.delete(Objects.requireNonNull(lookupKey));
            return false;
        }

        String storedTenantId = parts[0];
        Integer userId = Integer.parseInt(parts[1]);
        String sessionId = parts[2];

        if (!storedTenantId.equals(tenantId)) {
            log.warn("Logout: tenant mismatch");
            return false;
        }

        // Delete session hash
        String sessKey = sessionKey(tenantId, userId, sessionId);
        redisTemplate.delete(Objects.requireNonNull(sessKey));

        // Delete token lookup
        redisTemplate.delete(Objects.requireNonNull(lookupKey));

        // Remove from session index
        String indexKey = sessionsIndexKey(tenantId, userId);
        redisTemplate.opsForSet().remove(Objects.requireNonNull(indexKey), sessionId);

        log.info("Session deleted for user {} in tenant {}: sessionId={}", userId, tenantId, sessionId);
        return true;
    }

    // ─── Concurrent session eviction ───────────────────────────────────

    private void enforceConcurrentLimit(String tenantId, Integer userId, String indexKey, int maxSessions) {
        Set<String> existingSessions = redisTemplate.opsForSet().members(Objects.requireNonNull(indexKey));
        if (existingSessions == null || existingSessions.isEmpty()) {
            return;
        }

        // Clean up sessions that have already expired (TTL gone but still in SET)
        List<String> activeSessions = new ArrayList<>();
        for (String sid : existingSessions) {
            String sessKey = sessionKey(tenantId, userId, sid);
            Boolean exists = redisTemplate.hasKey(Objects.requireNonNull(sessKey));
            if (Boolean.TRUE.equals(exists)) {
                activeSessions.add(sid);
            } else {
                // Session expired, remove from index
                redisTemplate.opsForSet().remove(Objects.requireNonNull(indexKey), sid);
            }
        }

        // Evict oldest sessions if at or over limit
        if (activeSessions.size() >= maxSessions) {
            // Sort by created_at to find oldest
            activeSessions.sort((a, b) -> {
                String keyA = sessionKey(tenantId, userId, a);
                String keyB = sessionKey(tenantId, userId, b);
                String createdA = (String) redisTemplate.opsForHash().get(Objects.requireNonNull(keyA), "created_at");
                String createdB = (String) redisTemplate.opsForHash().get(Objects.requireNonNull(keyB), "created_at");
                if (createdA == null)
                    return -1;
                if (createdB == null)
                    return 1;
                return createdA.compareTo(createdB);
            });

            int toEvict = activeSessions.size() - maxSessions + 1; // +1 to make room for new session
            for (int i = 0; i < toEvict; i++) {
                String sid = activeSessions.get(i);
                evictSession(tenantId, userId, sid);
            }

            log.info("Evicted {} oldest session(s) for user {} in tenant {}", toEvict, userId, tenantId);
        }
    }

    private void evictSession(String tenantId, Integer userId, String sessionId) {
        String sessKey = sessionKey(tenantId, userId, sessionId);

        // Get token hash to delete lookup key
        String tokenHash = (String) redisTemplate.opsForHash().get(Objects.requireNonNull(sessKey),
                "refresh_token_hash");
        if (tokenHash != null) {
            redisTemplate.delete(Objects.requireNonNull(tokenLookupKey(tokenHash)));
        }

        // Delete session
        redisTemplate.delete(Objects.requireNonNull(sessKey));

        // Remove from index
        String indexKey = sessionsIndexKey(tenantId, userId);
        redisTemplate.opsForSet().remove(Objects.requireNonNull(indexKey), sessionId);
    }

    // ─── Result records ────────────────────────────────────────────────

    public record SessionCreateResult(
            String sessionId,
            String refreshToken,
            long refreshExpiryMinutes) {
    }

    public record SessionRefreshResult(
            Integer userId,
            String sessionId,
            String newRefreshToken,
            long refreshExpiryMinutes) {
    }
}
