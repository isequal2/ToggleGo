package com.togglegopayments.reconcile.model;

import com.togglegopayments.common.model.TenantAware;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "reconciliation_records")
public class ReconciliationRecord extends TenantAware {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "original_file_id")
    private UUID originalFileId;
    
    @Column(name = "ack_file_id")
    private UUID ackFileId;
    
    @Column(name = "payment_reference")
    private String paymentReference;
    
    @Column(name = "end_to_end_id")
    private String endToEndId;
    
    @Column(name = "expected_amount", precision = 19, scale = 2)
    private BigDecimal expectedAmount;
    
    @Column(name = "actual_amount", precision = 19, scale = 2)
    private BigDecimal actualAmount;
    
    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private ReconciliationStatus status;
    
    @Column(name = "match_type")
    @Enumerated(EnumType.STRING)
    private MatchType matchType;
    
    @Column(name = "exception_reason", columnDefinition = "TEXT")
    private String exceptionReason;
    
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public UUID getOriginalFileId() {
        return originalFileId;
    }
    
    public void setOriginalFileId(UUID originalFileId) {
        this.originalFileId = originalFileId;
    }
    
    public UUID getAckFileId() {
        return ackFileId;
    }
    
    public void setAckFileId(UUID ackFileId) {
        this.ackFileId = ackFileId;
    }
    
    public String getPaymentReference() {
        return paymentReference;
    }
    
    public void setPaymentReference(String paymentReference) {
        this.paymentReference = paymentReference;
    }
    
    public String getEndToEndId() {
        return endToEndId;
    }
    
    public void setEndToEndId(String endToEndId) {
        this.endToEndId = endToEndId;
    }
    
    public BigDecimal getExpectedAmount() {
        return expectedAmount;
    }
    
    public void setExpectedAmount(BigDecimal expectedAmount) {
        this.expectedAmount = expectedAmount;
    }
    
    public BigDecimal getActualAmount() {
        return actualAmount;
    }
    
    public void setActualAmount(BigDecimal actualAmount) {
        this.actualAmount = actualAmount;
    }
    
    public ReconciliationStatus getStatus() {
        return status;
    }
    
    public void setStatus(ReconciliationStatus status) {
        this.status = status;
    }
    
    public MatchType getMatchType() {
        return matchType;
    }
    
    public void setMatchType(MatchType matchType) {
        this.matchType = matchType;
    }
    
    public String getExceptionReason() {
        return exceptionReason;
    }
    
    public void setExceptionReason(String exceptionReason) {
        this.exceptionReason = exceptionReason;
    }
    
    public enum ReconciliationStatus {
        MATCHED, MISMATCH, MISSING, EXCEPTION
    }
    
    public enum MatchType {
        EXACT, PARTIAL, NONE
    }
}

