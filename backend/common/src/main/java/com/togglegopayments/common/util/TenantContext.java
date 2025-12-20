package com.togglegopayments.common.util;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

public class TenantContext {

    private static final ThreadLocal<String> TENANT_ID = new ThreadLocal<>();

    public static String getCurrentTenantId() {
        String tenantId = getCurrentTenantIdOrNull();
        if (tenantId != null) {
            return tenantId;
        }
        throw new IllegalStateException("No tenant ID found in context or JWT token");
    }

    /**
     * Get current tenant ID without throwing exception.
     * Returns null if no tenant ID is available.
     * Useful for operations that don't strictly require tenant context.
     */
    public static String getCurrentTenantIdOrNull() {
        String tenantId = TENANT_ID.get();
        if (tenantId != null && !tenantId.isBlank()) {
            return tenantId;
        }

        // Try to extract from JWT token
        try {
            var authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
                String tenant = jwt.getClaimAsString("tenant_id");
                if (tenant != null && !tenant.isBlank()) {
                    return tenant;
                }
            }
        } catch (Exception e) {
            // Fall through
        }

        return null;
    }

    public static void setTenantId(String tenantId) {
        TENANT_ID.set(tenantId);
    }

    public static void clear() {
        TENANT_ID.remove();
    }
}
