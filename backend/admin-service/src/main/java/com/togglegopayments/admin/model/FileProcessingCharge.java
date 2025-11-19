package com.togglegopayments.admin.model;

import com.togglegopayments.common.model.TenantAware;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "file_processing_charges", indexes = {
    @Index(name = "idx_tenant_file", columnList = "tenant_id,file_id"),
    @Index(name = "idx_tenant_month", columnList = "tenant_id,charge_month,charge_year")
})
public class FileProcessingCharge extends TenantAware {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "file_id", nullable = false)
    private String fileId;
    
    @Column(name = "charge_amount", nullable = false, precision = 10, scale = 4)
    private BigDecimal chargeAmount;
    
    @Column(name = "charge_month", nullable = false)
    private Integer chargeMonth; // 1-12
    
    @Column(name = "charge_year", nullable = false)
    private Integer chargeYear;
    
    @Column(name = "plan_name")
    @Enumerated(EnumType.STRING)
    private BillingPlan.PlanName planName;
    
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getFileId() {
        return fileId;
    }
    
    public void setFileId(String fileId) {
        this.fileId = fileId;
    }
    
    public BigDecimal getChargeAmount() {
        return chargeAmount;
    }
    
    public void setChargeAmount(BigDecimal chargeAmount) {
        this.chargeAmount = chargeAmount;
    }
    
    public Integer getChargeMonth() {
        return chargeMonth;
    }
    
    public void setChargeMonth(Integer chargeMonth) {
        this.chargeMonth = chargeMonth;
    }
    
    public Integer getChargeYear() {
        return chargeYear;
    }
    
    public void setChargeYear(Integer chargeYear) {
        this.chargeYear = chargeYear;
    }
    
    public BillingPlan.PlanName getPlanName() {
        return planName;
    }
    
    public void setPlanName(BillingPlan.PlanName planName) {
        this.planName = planName;
    }
}

