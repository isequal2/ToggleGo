package com.togglegopayments.admin.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "billing_plans")
public class BillingPlan {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "plan_name", nullable = false, unique = true)
    @Enumerated(EnumType.STRING)
    private PlanName planName;
    
    @Column(name = "monthly_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal monthlyFee;
    
    @Column(name = "price_per_file", nullable = false, precision = 10, scale = 4)
    private BigDecimal pricePerFile;
    
    @Column(name = "included_files", nullable = false)
    private Integer includedFiles;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public PlanName getPlanName() {
        return planName;
    }
    
    public void setPlanName(PlanName planName) {
        this.planName = planName;
    }
    
    public BigDecimal getMonthlyFee() {
        return monthlyFee;
    }
    
    public void setMonthlyFee(BigDecimal monthlyFee) {
        this.monthlyFee = monthlyFee;
    }
    
    public BigDecimal getPricePerFile() {
        return pricePerFile;
    }
    
    public void setPricePerFile(BigDecimal pricePerFile) {
        this.pricePerFile = pricePerFile;
    }
    
    public Integer getIncludedFiles() {
        return includedFiles;
    }
    
    public void setIncludedFiles(Integer includedFiles) {
        this.includedFiles = includedFiles;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public enum PlanName {
        FREE,
        BASIC,
        PROFESSIONAL,
        ENTERPRISE
    }
}

