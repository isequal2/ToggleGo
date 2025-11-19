package com.togglegopayments.ingest.service;

import com.togglegopayments.common.event.EventPublisher;
import com.togglegopayments.common.event.EventType;
import com.togglegopayments.common.util.TenantContext;
import com.togglegopayments.ingest.model.IngestedFile;
import com.togglegopayments.ingest.repository.IngestedFileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class IngestService {
    
    private static final Logger logger = LoggerFactory.getLogger(IngestService.class);
    
    private final IngestedFileRepository repository;
    private final StorageService storageService;
    private final EventPublisher eventPublisher;
    
    public IngestService(
            IngestedFileRepository repository,
            StorageService storageService,
            EventPublisher eventPublisher) {
        this.repository = repository;
        this.storageService = storageService;
        this.eventPublisher = eventPublisher;
    }
    
    @Transactional
    public IngestedFile ingestFile(String fileName, InputStream inputStream, String contentType, long size) {
        String tenantId = TenantContext.getCurrentTenantId();
        
        // Read file content into byte array to allow multiple reads
        byte[] fileContent = readInputStream(inputStream, size);
        
        // Calculate file hash for idempotency
        String fileHash = calculateHash(fileContent);
        
        // Check for duplicate
        Optional<IngestedFile> existing = repository.findByTenantIdAndFileHash(tenantId, fileHash);
        if (existing.isPresent()) {
            logger.warn("Duplicate file detected: {} (ID: {}) for tenant: {}", fileName, existing.get().getId(), tenantId);
            // Include existing file ID in exception message for controller to extract
            throw new IllegalArgumentException("File already ingested (duplicate detected): " + existing.get().getId());
        }
        
        // Store file
        String storagePath = storageService.storeFile(tenantId, fileName, new java.io.ByteArrayInputStream(fileContent), contentType, size);
        
        // Create record
        IngestedFile file = new IngestedFile();
        file.setTenantId(tenantId);
        file.setFileName(fileName);
        file.setFileHash(fileHash);
        file.setFileSize(size);
        file.setContentType(contentType);
        file.setStoragePath(storagePath);
        file.setStatus(IngestedFile.IngestStatus.COMPLETED);
        
        file = repository.save(file);
        
        // Emit event
        Map<String, Object> eventPayload = new HashMap<>();
        eventPayload.put("fileId", file.getId().toString());
        eventPayload.put("fileName", fileName);
        eventPayload.put("storagePath", storagePath);
        eventPayload.put("contentType", contentType);
        eventPayload.put("fileSize", size);
        
        eventPublisher.publish(EventType.INGEST_EVENT, tenantId, eventPayload);
        
        logger.info("Ingested file: {} (ID: {}) for tenant: {}", fileName, file.getId(), tenantId);
        
        return file;
    }
    
    private byte[] readInputStream(InputStream inputStream, long size) {
        try {
            if (size > Integer.MAX_VALUE) {
                throw new IllegalArgumentException("File too large: " + size);
            }
            byte[] buffer = new byte[(int) size];
            int totalRead = 0;
            int bytesRead;
            while (totalRead < buffer.length && (bytesRead = inputStream.read(buffer, totalRead, buffer.length - totalRead)) != -1) {
                totalRead += bytesRead;
            }
            if (totalRead != buffer.length) {
                byte[] actualContent = new byte[totalRead];
                System.arraycopy(buffer, 0, actualContent, 0, totalRead);
                return actualContent;
            }
            return buffer;
        } catch (Exception e) {
            throw new RuntimeException("Failed to read file content", e);
        }
    }
    
    private String calculateHash(byte[] content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(content);
            byte[] hash = digest.digest();
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Failed to calculate file hash", e);
        }
    }
    
    public java.util.List<IngestedFile> listFiles() {
        String tenantId = TenantContext.getCurrentTenantId();
        return repository.findByTenantIdOrderByCreatedAtDesc(tenantId);
    }
    
    public Page<IngestedFile> listFiles(Pageable pageable, String status, String fileName) {
        String tenantId = TenantContext.getCurrentTenantId();
        Specification<IngestedFile> spec = Specification.where((root, query, cb) -> 
            cb.equal(root.get("tenantId"), tenantId));
        
        if (status != null && !status.isEmpty()) {
            spec = spec.and((root, query, cb) -> 
                cb.equal(root.get("status"), IngestedFile.IngestStatus.valueOf(status)));
        }
        
        if (fileName != null && !fileName.isEmpty()) {
            spec = spec.and((root, query, cb) -> 
                cb.like(cb.lower(root.get("fileName")), "%" + fileName.toLowerCase() + "%"));
        }
        
        return repository.findAll(spec, pageable);
    }
    
    public Optional<IngestedFile> getFile(UUID fileId) {
        String tenantId = TenantContext.getCurrentTenantId();
        return repository.findById(fileId)
                .filter(f -> f.getTenantId().equals(tenantId));
    }
    
    @Transactional
    public void deleteFile(UUID fileId) {
        String tenantId = TenantContext.getCurrentTenantId();
        Optional<IngestedFile> file = repository.findById(fileId)
                .filter(f -> f.getTenantId().equals(tenantId));
        
        if (file.isPresent()) {
            // Delete from storage
            try {
                storageService.deleteFile(file.get().getStoragePath());
            } catch (Exception e) {
                logger.warn("Failed to delete file from storage: {}", file.get().getStoragePath(), e);
            }
            
            // Delete from database
            repository.delete(file.get());
            logger.info("Deleted file: {} for tenant: {}", fileId, tenantId);
        } else {
            throw new IllegalArgumentException("File not found: " + fileId);
        }
    }
}

