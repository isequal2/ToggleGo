package com.togglegopayments.ingest.model;

import com.togglegopayments.common.model.TenantAware;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "ingested_files", indexes = {
    @Index(name = "idx_tenant_hash", columnList = "tenant_id,file_hash")
})
public class IngestedFile extends TenantAware {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "file_name", nullable = false)
    private String fileName;
    
    @Column(name = "file_hash", nullable = false, length = 64)
    private String fileHash;
    
    @Column(name = "file_size")
    private Long fileSize;
    
    @Column(name = "content_type")
    private String contentType;
    
    @Column(name = "storage_path", nullable = false)
    private String storagePath;
    
    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private IngestStatus status = IngestStatus.UPLOADED;
    
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getFileName() {
        return fileName;
    }
    
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
    
    public String getFileHash() {
        return fileHash;
    }
    
    public void setFileHash(String fileHash) {
        this.fileHash = fileHash;
    }
    
    public Long getFileSize() {
        return fileSize;
    }
    
    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }
    
    public String getContentType() {
        return contentType;
    }
    
    public void setContentType(String contentType) {
        this.contentType = contentType;
    }
    
    public String getStoragePath() {
        return storagePath;
    }
    
    public void setStoragePath(String storagePath) {
        this.storagePath = storagePath;
    }
    
    public IngestStatus getStatus() {
        return status;
    }
    
    public void setStatus(IngestStatus status) {
        this.status = status;
    }
    
    public enum IngestStatus {
        UPLOADED, PROCESSING, TRANSFORMED, FAILED
    }
}

