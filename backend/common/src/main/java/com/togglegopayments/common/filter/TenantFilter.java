package com.togglegopayments.common.filter;

import com.togglegopayments.common.util.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(1)
public class TenantFilter extends OncePerRequestFilter {
    
    private static final Logger logger = LoggerFactory.getLogger(TenantFilter.class);
    private static final String TENANT_HEADER = "X-Tenant-ID";
    
    @Value("${app.default-tenant-id:default-tenant}")
    private String defaultTenantId;
    
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {
        
        try {
            // Extract tenant ID from header or use default
            String tenantId = request.getHeader(TENANT_HEADER);
            if (tenantId == null || tenantId.isBlank()) {
                tenantId = defaultTenantId;
                logger.debug("No tenant header found, using default tenant: {}", tenantId);
            } else {
                logger.debug("Extracted tenant ID from header: {}", tenantId);
            }
            
            // Set tenant in context
            TenantContext.setTenantId(tenantId);
            
            // Continue filter chain
            filterChain.doFilter(request, response);
        } finally {
            // Always clear tenant context after request
            TenantContext.clear();
        }
    }
}

