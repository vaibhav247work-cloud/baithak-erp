package com.baithak.security.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

/**
 * Reads per-tenant token configuration from Redis.
 * Falls back to application.yml defaults when Redis config is missing.
 *
 * Redis key: baithak:{tenantId}:config (HASH)
 * Fields:
 * - access_token_expiry_minutes
 * - refresh_token_expiry_minutes
 * - max_concurrent_sessions
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TenantTokenConfigService {

    private final RedisTemplate<String, String> redisTemplate;

    @Value("${app.security.token.default-access-expiry-minutes:1440}")
    private long defaultAccessExpiryMinutes;

    @Value("${app.security.token.default-refresh-expiry-minutes:10080}")
    private long defaultRefreshExpiryMinutes;

    @Value("${app.security.token.default-max-concurrent-sessions:10}")
    private int defaultMaxConcurrentSessions;

    private String configKey(String tenantId) {
        return "baithak:" + tenantId + ":config";
    }

    /**
     * Get access token expiry in minutes for the given tenant.
     */
    public long getAccessTokenExpiryMinutes(String tenantId) {
        return getLongConfig(tenantId, "access_token_expiry_minutes", defaultAccessExpiryMinutes);
    }

    /**
     * Get refresh token expiry in minutes for the given tenant.
     */
    public long getRefreshTokenExpiryMinutes(String tenantId) {
        return getLongConfig(tenantId, "refresh_token_expiry_minutes", defaultRefreshExpiryMinutes);
    }

    /**
     * Get max concurrent sessions for the given tenant.
     */
    public int getMaxConcurrentSessions(String tenantId) {
        return (int) getLongConfig(tenantId, "max_concurrent_sessions", defaultMaxConcurrentSessions);
    }

    private long getLongConfig(String tenantId, String field, long defaultValue) {
        try {
            Object value = redisTemplate.opsForHash().get(java.util.Objects.requireNonNull(configKey(tenantId)),
                    (Object) java.util.Objects.requireNonNull(field));
            if (value != null) {
                return Long.parseLong(value.toString());
            }
        } catch (Exception e) {
            log.warn("Failed to read Redis config {}.{}, using default: {}",
                    configKey(tenantId), field, defaultValue, e);
        }
        return defaultValue;
    }
}
