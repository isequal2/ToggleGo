package com.togglegopayments.admin.model;

import com.togglegopayments.common.model.TenantAware;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "usage_records", indexes = {
    @Index(name = "idx_tenant_date", columnList = "tenant_id,record_date"),
    @Index(name = "idx_tenant_type", columnList = "tenant_id,usage_type")
})
public class UsageRecord extends TenantAware {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "usage_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private UsageType usageType;
    
    @Column(name = "entity_id")
    private String entityId; // fileId, transformationId, etc.
    
    @Column(name = "record_date", nullable = false)
    private java.time.LocalDate recordDate;
    
    @Column(name = "metadata", columnDefinition = "TEXT")
    private String metadata; // JSON string for additional data
    
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public UsageType getUsageType() {
        return usageType;
    }
    
    public void setUsageType(UsageType usageType) {
        this.usageType = usageType;
    }
    
    public String getEntityId() {
        return entityId;
    }
    
    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }
    
    public java.time.LocalDate getRecordDate() {
        return recordDate;
    }
    
    public void setRecordDate(java.time.LocalDate recordDate) {
        this.recordDate = recordDate;
    }
    
    public String getMetadata() {
        return metadata;
    }
    
    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }
    
    public enum UsageType {
        FILE_PROCESSED,
        TRANSFORMATION,
        API_CALL,
        STORAGE_USED
    }
}

