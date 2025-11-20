package com.togglegopayments.ingest.service;

import com.togglegopayments.ingest.model.IngestedFile;
import com.togglegopayments.ingest.repository.IngestedFileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class FileStatusService {
    
    private static final Logger logger = LoggerFactory.getLogger(FileStatusService.class);
    
    @Autowired
    private IngestedFileRepository repository;
    
    @Transactional
    public void updateFileStatus(String tenantId, String fileId, IngestedFile.IngestStatus status) {
        try {
            UUID uuid = UUID.fromString(fileId);
            repository.findById(uuid)
                    .filter(file -> file.getTenantId().equals(tenantId))
                    .ifPresentOrElse(
                            file -> {
                                IngestedFile.IngestStatus oldStatus = file.getStatus();
                                file.setStatus(status);
                                repository.save(file);
                                logger.info("Updated file {} status from {} to {}", fileId, oldStatus, status);
                            },
                            () -> logger.warn("File not found: {} for tenant: {}", fileId, tenantId)
                    );
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid file ID format: {}", fileId);
        } catch (Exception e) {
            logger.error("Failed to update file status for file: {}", fileId, e);
        }
    }
}

