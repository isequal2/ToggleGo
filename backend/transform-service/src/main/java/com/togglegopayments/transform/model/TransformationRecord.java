package com.togglegopayments.transform.model;

import com.togglegopayments.common.model.TenantAware;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "transformation_records", indexes = {
    @Index(name = "idx_tenant_file", columnList = "tenant_id,source_file_id"),
    @Index(name = "idx_tenant_bank", columnList = "tenant_id,bank_id"),
    @Index(name = "idx_tenant_status", columnList = "tenant_id,status")
})
public class TransformationRecord extends TenantAware {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "source_file_id", nullable = false)
    private String sourceFileId;
    
    @Column(name = "source_storage_path", nullable = false)
    private String sourceStoragePath;
    
    @Column(name = "transformed_storage_path")
    private String transformedStoragePath;
    
    @Column(name = "bank_id", nullable = false)
    private String bankId;
    
    @Column(name = "mapping_version")
    private Integer mappingVersion;
    
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private TransformationStatus status;
    
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;
    
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getSourceFileId() {
        return sourceFileId;
    }
    
    public void setSourceFileId(String sourceFileId) {
        this.sourceFileId = sourceFileId;
    }
    
    public String getSourceStoragePath() {
        return sourceStoragePath;
    }
    
    public void setSourceStoragePath(String sourceStoragePath) {
        this.sourceStoragePath = sourceStoragePath;
    }
    
    public String getTransformedStoragePath() {
        return transformedStoragePath;
    }
    
    public void setTransformedStoragePath(String transformedStoragePath) {
        this.transformedStoragePath = transformedStoragePath;
    }
    
    public String getBankId() {
        return bankId;
    }
    
    public void setBankId(String bankId) {
        this.bankId = bankId;
    }
    
    public Integer getMappingVersion() {
        return mappingVersion;
    }
    
    public void setMappingVersion(Integer mappingVersion) {
        this.mappingVersion = mappingVersion;
    }
    
    public TransformationStatus getStatus() {
        return status;
    }
    
    public void setStatus(TransformationStatus status) {
        this.status = status;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public enum TransformationStatus {
        PENDING,
        IN_PROGRESS,
        COMPLETED,
        FAILED
    }
}

