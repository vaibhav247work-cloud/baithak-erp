package com.baithak.tenant;

import lombok.extern.slf4j.Slf4j;

/**
 * Thread-local context for storing current tenant identifier.
 */
@Slf4j
public class TenantContext {
    
    private static final ThreadLocal<String> CURRENT_TENANT = new ThreadLocal<>();
    private static final String DEFAULT_TENANT = "public";

    private TenantContext() {
        // Private constructor to prevent instantiation
    }

    public static void setTenantId(String tenantId) {
        log.debug("Setting tenant to: {}", tenantId);
        CURRENT_TENANT.set(tenantId);
    }

    public static String getTenantId() {
        String tenantId = CURRENT_TENANT.get();
        return tenantId != null ? tenantId : DEFAULT_TENANT;
    }

    public static void clear() {
        log.debug("Clearing tenant context");
        CURRENT_TENANT.remove();
    }
}
