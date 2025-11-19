package com.togglegopayments.admin.controller;

import com.togglegopayments.admin.model.FileProcessingCharge;
import com.togglegopayments.admin.service.BillingService;
import com.togglegopayments.common.util.TenantContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/billing")
@Tag(name = "Billing", description = "Billing and usage management")
public class BillingController {
    
    private final BillingService billingService;
    
    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }
    
    @GetMapping("/usage")
    @Operation(summary = "Get usage statistics")
    public ResponseEntity<Map<String, Object>> getUsageStats(
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year) {
        String tenantId = TenantContext.getCurrentTenantId();
        var stats = billingService.getUsageStats(tenantId, month, year);
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/charges")
    @Operation(summary = "Get file processing charges")
    public ResponseEntity<List<Map<String, Object>>> getCharges(
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year) {
        String tenantId = TenantContext.getCurrentTenantId();
        var charges = billingService.getFileCharges(tenantId, month, year);
        List<Map<String, Object>> result = charges.stream().map(charge -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", charge.getId().toString());
            map.put("fileId", charge.getFileId());
            map.put("chargeAmount", charge.getChargeAmount());
            map.put("chargeMonth", charge.getChargeMonth());
            map.put("chargeYear", charge.getChargeYear());
            map.put("planName", charge.getPlanName() != null ? charge.getPlanName().name() : null);
            return map;
        }).toList();
        return ResponseEntity.ok(result);
    }
}

