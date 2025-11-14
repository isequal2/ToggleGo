package com.togglegopayments.ack.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.togglegopayments.ack.model.AcknowledgmentFile;
import com.togglegopayments.ack.repository.AcknowledgmentFileRepository;
import com.togglegopayments.common.event.EventPublisher;
import com.togglegopayments.common.event.EventType;
import com.togglegopayments.common.util.TenantContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class AckService {
    
    private static final Logger logger = LoggerFactory.getLogger(AckService.class);
    
    @Autowired
    private AcknowledgmentFileRepository repository;
    
    @Autowired
    private EventPublisher eventPublisher;
    
    private final MinioClient minioClient;
    private final String bucketName;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public AckService(
            @Value("${storage.minio.endpoint:http://localhost:9000}") String endpoint,
            @Value("${storage.minio.access-key:minioadmin}") String accessKey,
            @Value("${storage.minio.secret-key:minioadmin}") String secretKey,
            @Value("${storage.bucket-name:payments}") String bucketName) {
        this.bucketName = bucketName;
        this.minioClient = MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
    }
    
    @Transactional
    public AcknowledgmentFile processAcknowledgment(String fileName, InputStream fileStream, String contentType, long size) {
        String tenantId = TenantContext.getCurrentTenantId();
        
        // Determine file type
        AcknowledgmentFile.FileType fileType = determineFileType(fileName, contentType);
        
        // Store file
        String storagePath = storeFile(tenantId, fileName, fileStream, size);
        
        // Create record
        AcknowledgmentFile ackFile = new AcknowledgmentFile();
        ackFile.setTenantId(tenantId);
        ackFile.setFileName(fileName);
        ackFile.setFileType(fileType);
        ackFile.setStoragePath(storagePath);
        ackFile.setStatus(AcknowledgmentFile.ProcessStatus.PROCESSING);
        
        ackFile = repository.save(ackFile);
        
        // Parse and extract payment references
        Map<String, Object> parsedData = parseAcknowledgment(storagePath, fileType);
        
        // Emit reconciliation event
        Map<String, Object> eventPayload = new HashMap<>();
        eventPayload.put("ackFileId", ackFile.getId().toString());
        eventPayload.put("storagePath", storagePath);
        eventPayload.put("fileType", fileType.name());
        eventPayload.put("parsedData", parsedData);
        
        eventPublisher.publish(EventType.ACK_RECEIVED, tenantId, eventPayload);
        
        ackFile.setStatus(AcknowledgmentFile.ProcessStatus.COMPLETED);
        ackFile.setProcessedAt(java.time.Instant.now());
        repository.save(ackFile);
        
        logger.info("Processed acknowledgment file: {} (ID: {}) for tenant: {}", fileName, ackFile.getId(), tenantId);
        
        return ackFile;
    }
    
    private AcknowledgmentFile.FileType determineFileType(String fileName, String contentType) {
        if (fileName.contains("pain.002") || fileName.contains("PAIN.002")) {
            return AcknowledgmentFile.FileType.PAIN_002;
        } else if (fileName.contains("camt.053") || fileName.contains("CAMT.053")) {
            return AcknowledgmentFile.FileType.CAMT_053;
        }
        // Default based on content type or file extension
        return AcknowledgmentFile.FileType.PAIN_002;
    }
    
    private String storeFile(String tenantId, String fileName, InputStream fileStream, long size) {
        String objectName = String.format("acks/%s/%s/%s", tenantId, UUID.randomUUID(), fileName);
        
        try {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .stream(fileStream, size, -1)
                    .contentType("application/xml")
                    .build());
            
            return objectName;
        } catch (Exception e) {
            logger.error("Failed to store acknowledgment file", e);
            throw new RuntimeException("File storage failed", e);
        }
    }
    
    private Map<String, Object> parseAcknowledgment(String storagePath, AcknowledgmentFile.FileType fileType) {
        // Simplified parsing - in production would use proper XML parsing
        Map<String, Object> parsed = new HashMap<>();
        parsed.put("fileType", fileType.name());
        parsed.put("storagePath", storagePath);
        
        // In production, would parse XML and extract:
        // - Original message IDs
        // - Payment statuses
        // - Transaction references
        // - Amounts and dates
        
        return parsed;
    }
}

