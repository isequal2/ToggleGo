package com.togglegopayments.admin.controller;

import com.togglegopayments.admin.service.FeatureService;
import com.togglegopayments.common.util.TenantContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/features")
@Tag(name = "Features", description = "Feature access and limits")
public class FeatureController {
    
    private final FeatureService featureService;
    
    public FeatureController(FeatureService featureService) {
        this.featureService = featureService;
    }
    
    @GetMapping("/check")
    @Operation(summary = "Check if feature is accessible")
    public ResponseEntity<Map<String, Object>> checkFeature(@RequestParam String feature) {
        String tenantId = TenantContext.getCurrentTenantId();
        boolean hasAccess = featureService.checkFeatureAccess(tenantId, feature);
        Map<String, Object> response = new HashMap<>();
        response.put("hasAccess", hasAccess);
        response.put("feature", feature);
        if (!hasAccess) {
            response.put("message", "Feature not available in your plan");
        }
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/limits")
    @Operation(summary = "Get usage limits")
    public ResponseEntity<Map<String, Object>> getUsageLimits() {
        String tenantId = TenantContext.getCurrentTenantId();
        var limits = featureService.getUsageLimits(tenantId);
        return ResponseEntity.ok(limits);
    }
    
    @PostMapping("/file-processing/check")
    @Operation(summary = "Check if file processing is allowed")
    public ResponseEntity<Map<String, Object>> checkFileProcessing() {
        String tenantId = TenantContext.getCurrentTenantId();
        boolean allowed = featureService.checkFileProcessingAllowed(tenantId);
        Map<String, Object> response = new HashMap<>();
        response.put("allowed", allowed);
        if (!allowed) {
            response.put("message", "File processing not allowed. Please check your subscription status.");
            return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED).body(response);
        }
        return ResponseEntity.ok(response);
    }
}

