package com.togglegopayments.ack.model;

import com.togglegopayments.common.model.TenantAware;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "acknowledgment_files")
public class AcknowledgmentFile extends TenantAware {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "file_name", nullable = false)
    private String fileName;
    
    @Column(name = "file_type")
    @Enumerated(EnumType.STRING)
    private FileType fileType;
    
    @Column(name = "storage_path", nullable = false)
    private String storagePath;
    
    @Column(name = "original_file_id")
    private UUID originalFileId;
    
    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private ProcessStatus status = ProcessStatus.PENDING;
    
    @Column(name = "processed_at")
    private java.time.Instant processedAt;
    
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
    
    public FileType getFileType() {
        return fileType;
    }
    
    public void setFileType(FileType fileType) {
        this.fileType = fileType;
    }
    
    public String getStoragePath() {
        return storagePath;
    }
    
    public void setStoragePath(String storagePath) {
        this.storagePath = storagePath;
    }
    
    public UUID getOriginalFileId() {
        return originalFileId;
    }
    
    public void setOriginalFileId(UUID originalFileId) {
        this.originalFileId = originalFileId;
    }
    
    public ProcessStatus getStatus() {
        return status;
    }
    
    public void setStatus(ProcessStatus status) {
        this.status = status;
    }
    
    public java.time.Instant getProcessedAt() {
        return processedAt;
    }
    
    public void setProcessedAt(java.time.Instant processedAt) {
        this.processedAt = processedAt;
    }
    
    public enum FileType {
        PAIN_002, CAMT_053
    }
    
    public enum ProcessStatus {
        PENDING, PROCESSING, COMPLETED, FAILED
    }
}

