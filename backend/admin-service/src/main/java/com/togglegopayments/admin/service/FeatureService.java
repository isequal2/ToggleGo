package com.togglegopayments.admin.service;

import com.togglegopayments.admin.model.Tenant;
import com.togglegopayments.admin.repository.TenantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Service
public class FeatureService {
    
    @Autowired
    private TenantRepository tenantRepository;
    
    @Autowired
    private BillingService billingService;
    
    public boolean checkFileProcessingAllowed(String tenantId) {
        Tenant tenant = tenantRepository.findByTenantId(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));
        
        if (tenant.getStatus() != Tenant.TenantStatus.ACTIVE) {
            return false;
        }
        
        // Check if tenant has payment method for over-limit processing
        // For now, allow if tenant is active
        // In production, check: tenant.getPaymentMethodId() != null
        return true;
    }
    
    public boolean checkFeatureAccess(String tenantId, String feature) {
        Tenant tenant = tenantRepository.findByTenantId(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));
        
        if (tenant.getStatus() != Tenant.TenantStatus.ACTIVE) {
            return false;
        }
        
        // Feature-specific checks based on plan
        Tenant.BillingPlan plan = tenant.getSubscriptionPlan();
        
        switch (feature) {
            case "API_ACCESS":
                return plan == Tenant.BillingPlan.PROFESSIONAL || plan == Tenant.BillingPlan.ENTERPRISE;
            case "CUSTOM_MAPPINGS":
                return plan != Tenant.BillingPlan.FREE;
            case "PRIORITY_SUPPORT":
                return plan == Tenant.BillingPlan.PROFESSIONAL || plan == Tenant.BillingPlan.ENTERPRISE;
            case "ADVANCED_ANALYTICS":
                return plan == Tenant.BillingPlan.ENTERPRISE;
            default:
                return true; // Default allow
        }
    }
    
    public Map<String, Object> getUsageLimits(String tenantId) {
        Tenant tenant = tenantRepository.findByTenantId(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));
        
        LocalDate now = LocalDate.now();
        var stats = billingService.getUsageStats(tenantId, now.getMonthValue(), now.getYear());
        
        Map<String, Object> limits = new java.util.HashMap<>();
        limits.put("filesProcessed", stats.get("filesProcessed"));
        limits.put("includedFiles", stats.get("includedFiles"));
        limits.put("remainingFiles", Math.max(0, (Integer) stats.get("includedFiles") - (Long) stats.get("filesProcessed")));
        limits.put("plan", tenant.getSubscriptionPlan().name());
        
        return limits;
    }
}

