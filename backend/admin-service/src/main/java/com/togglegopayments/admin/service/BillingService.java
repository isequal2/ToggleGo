package com.togglegopayments.admin.service;

import com.togglegopayments.admin.model.*;
import com.togglegopayments.admin.repository.*;
import com.togglegopayments.admin.model.BillingPlan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Service
public class BillingService {
    
    @Autowired
    private TenantRepository tenantRepository;
    
    @Autowired
    private FileProcessingChargeRepository chargeRepository;
    
    @Autowired
    private UsageRecordRepository usageRepository;
    
    // Plan pricing configuration
    private static final Map<Tenant.BillingPlan, PlanPricing> PLAN_PRICING = new HashMap<>();
    
    static {
        PLAN_PRICING.put(Tenant.BillingPlan.FREE, new PlanPricing(
                BigDecimal.ZERO, BigDecimal.ZERO, 10
        ));
        PLAN_PRICING.put(Tenant.BillingPlan.BASIC, new PlanPricing(
                new BigDecimal("99.00"), new BigDecimal("0.50"), 100
        ));
        PLAN_PRICING.put(Tenant.BillingPlan.PROFESSIONAL, new PlanPricing(
                new BigDecimal("499.00"), new BigDecimal("0.25"), 1000
        ));
        PLAN_PRICING.put(Tenant.BillingPlan.ENTERPRISE, new PlanPricing(
                new BigDecimal("999.00"), new BigDecimal("0.10"), 10000
        ));
    }
    
    private record PlanPricing(BigDecimal monthlyFee, BigDecimal pricePerFile, Integer includedFiles) {}
    
    @Transactional
    public FileProcessingCharge recordFileProcessing(String tenantId, String fileId) {
        Tenant tenant = tenantRepository.findByTenantId(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));
        
        Tenant.BillingPlan plan = tenant.getSubscriptionPlan();
        PlanPricing pricing = PLAN_PRICING.get(plan);
        
        if (pricing == null) {
            throw new IllegalStateException("Invalid billing plan: " + plan);
        }
        
        LocalDate now = LocalDate.now();
        int month = now.getMonthValue();
        int year = now.getYear();
        
        // Count files processed this month
        long filesThisMonth = chargeRepository.countByTenantIdAndChargeMonthAndChargeYear(tenantId, month, year);
        
        // Calculate charge
        BigDecimal chargeAmount = BigDecimal.ZERO;
        if (filesThisMonth >= pricing.includedFiles()) {
            // Charge per file after included limit
            chargeAmount = pricing.pricePerFile();
        }
        
        // Create charge record
        FileProcessingCharge charge = new FileProcessingCharge();
        charge.setTenantId(tenantId);
        charge.setFileId(fileId);
        charge.setChargeAmount(chargeAmount);
        charge.setChargeMonth(month);
        charge.setChargeYear(year);
        // Convert Tenant.BillingPlan to BillingPlan.PlanName enum
        BillingPlan.PlanName planName = switch (plan) {
            case FREE -> BillingPlan.PlanName.FREE;
            case BASIC -> BillingPlan.PlanName.BASIC;
            case PROFESSIONAL -> BillingPlan.PlanName.PROFESSIONAL;
            case ENTERPRISE -> BillingPlan.PlanName.ENTERPRISE;
        };
        charge.setPlanName(planName);
        
        charge = chargeRepository.save(charge);
        
        // Record usage
        UsageRecord usage = new UsageRecord();
        usage.setTenantId(tenantId);
        usage.setUsageType(UsageRecord.UsageType.FILE_PROCESSED);
        usage.setEntityId(fileId);
        usage.setRecordDate(now);
        usageRepository.save(usage);
        
        return charge;
    }
    
    public Map<String, Object> getUsageStats(String tenantId, Integer month, Integer year) {
        if (month == null || year == null) {
            LocalDate now = LocalDate.now();
            month = now.getMonthValue();
            year = now.getYear();
        }
        
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
        
        List<FileProcessingCharge> charges = chargeRepository.findByTenantIdAndChargeMonthAndChargeYear(tenantId, month, year);
        long filesProcessed = usageRepository.countByTenantIdAndUsageTypeAndRecordDateBetween(
                tenantId, UsageRecord.UsageType.FILE_PROCESSED, startDate, endDate
        );
        
        BigDecimal totalCharges = charges.stream()
                .map(FileProcessingCharge::getChargeAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Tenant tenant = tenantRepository.findByTenantId(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));
        PlanPricing pricing = PLAN_PRICING.get(tenant.getSubscriptionPlan());
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("filesProcessed", filesProcessed);
        stats.put("includedFiles", pricing.includedFiles());
        stats.put("filesOverLimit", Math.max(0, filesProcessed - pricing.includedFiles()));
        stats.put("totalCharges", totalCharges.setScale(2, RoundingMode.HALF_UP));
        stats.put("monthlyFee", pricing.monthlyFee());
        stats.put("pricePerFile", pricing.pricePerFile());
        stats.put("plan", tenant.getSubscriptionPlan().name());
        stats.put("month", month);
        stats.put("year", year);
        
        return stats;
    }
    
    public List<FileProcessingCharge> getFileCharges(String tenantId, Integer month, Integer year) {
        if (month == null || year == null) {
            LocalDate now = LocalDate.now();
            month = now.getMonthValue();
            year = now.getYear();
        }
        return chargeRepository.findByTenantIdAndChargeMonthAndChargeYear(tenantId, month, year);
    }
    
    public boolean checkFileProcessingAllowed(String tenantId) {
        Tenant tenant = tenantRepository.findByTenantId(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));
        
        if (tenant.getStatus() != Tenant.TenantStatus.ACTIVE) {
            return false;
        }
        
        // Check if tenant has payment method (for over-limit processing)
        // For now, we allow if tenant is active
        // In production, check paymentMethodId != null
        return true;
    }
}

