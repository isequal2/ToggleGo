package com.togglegopayments.transform.controller;

import com.togglegopayments.common.util.TenantContext;
import com.togglegopayments.ingest.service.IngestService;
import com.togglegopayments.ingest.service.StorageService;
import com.togglegopayments.transform.model.BankMapping;
import com.togglegopayments.transform.model.TransformationRecord;
import com.togglegopayments.transform.repository.BankMappingRepository;
import com.togglegopayments.transform.repository.TransformationRecordRepository;
import com.togglegopayments.transform.service.TransformService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/transform")
public class TransformController {
    
    private final TransformService transformService;
    private final IngestService ingestService;
    private final BankMappingRepository bankMappingRepository;
    private final TransformationRecordRepository transformationRecordRepository;
    private final StorageService storageService;
    
    public TransformController(
            TransformService transformService, 
            IngestService ingestService,
            BankMappingRepository bankMappingRepository,
            TransformationRecordRepository transformationRecordRepository,
            StorageService storageService) {
        this.transformService = transformService;
        this.ingestService = ingestService;
        this.bankMappingRepository = bankMappingRepository;
        this.transformationRecordRepository = transformationRecordRepository;
        this.storageService = storageService;
    }
    
    @PostMapping("/files/{fileId}")
    public ResponseEntity<Map<String, Object>> transformFile(
            @PathVariable String fileId,
            @RequestBody Map<String, Object> request) {
        
        try {
            UUID uuid = UUID.fromString(fileId);
            String bankId = (String) request.get("bankId");
            Integer mappingVersion = null;
            if (request.get("mappingVersion") != null) {
                Object versionObj = request.get("mappingVersion");
                if (versionObj instanceof Integer) {
                    mappingVersion = (Integer) versionObj;
                } else if (versionObj instanceof Number) {
                    mappingVersion = ((Number) versionObj).intValue();
                }
            }
            
            if (bankId == null || bankId.isEmpty()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("error", "bankId is required");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Get file to retrieve storage path
            var fileOpt = ingestService.getFile(uuid);
            if (fileOpt.isEmpty()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("error", "File not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            var file = fileOpt.get();
            String storagePath = file.getStoragePath();
            
            // Capture tenant ID from current context before starting async thread
            String tenantId = com.togglegopayments.common.util.TenantContext.getCurrentTenantId();
            
            // Start transformation asynchronously (returns immediately)
            // The actual transformation happens in the background and status updates via events
            final String finalFileId = fileId;
            final String finalStoragePath = storagePath;
            final String finalBankId = bankId;
            final Integer finalMappingVersion = mappingVersion;
            final String finalTenantId = tenantId;
            
            org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(TransformController.class);
            logger.info("Starting async transformation for file: {} with bank: {} for tenant: {}", fileId, bankId, tenantId);
            
            new Thread(() -> {
                try {
                    // Set tenant context in the new thread
                    com.togglegopayments.common.util.TenantContext.setTenantId(finalTenantId);
                    logger.info("Async thread started for transformation of file: {}", finalFileId);
                    transformService.transform(finalFileId, finalStoragePath, finalBankId, finalMappingVersion);
                    logger.info("Async transformation completed successfully for file: {}", finalFileId);
                } catch (Exception e) {
                    logger.error("Error in async transformation thread for file: {}", finalFileId, e);
                    // Error handling is done in TransformService, but log here for visibility
                } finally {
                    // Clear tenant context after processing
                    com.togglegopayments.common.util.TenantContext.clear();
                }
            }).start();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Transformation started");
            response.put("fileId", fileId);
            return ResponseEntity.accepted().body(response);
            
        } catch (IllegalArgumentException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", "Invalid file ID format");
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", "Failed to start transformation: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    @PostMapping("/simulate")
    public ResponseEntity<Map<String, Object>> simulate(
            @RequestParam("fileId") String fileId,
            @RequestParam("storagePath") String storagePath,
            @RequestParam("bankId") String bankId,
            @RequestParam(value = "mappingVersion", required = false) Integer mappingVersion) {
        
        TransformService.TransformResult result = transformService.transform(fileId, storagePath, bankId, mappingVersion);
        
        if (result.isSuccess()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("transformedPath", result.getTransformedPath());
            response.put("preview", result.getTransformedContent());
            return ResponseEntity.ok(response);
        } else {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", result.getErrorMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    @GetMapping("/files/{fileId}/transformed")
    public ResponseEntity<Resource> getTransformedFile(@PathVariable String fileId) {
        try {
            UUID uuid = UUID.fromString(fileId);
            String tenantId = TenantContext.getCurrentTenantId();
            
            // Find transformation record
            List<TransformationRecord> records = transformationRecordRepository.findByTenantIdOrderByCreatedAtDesc(tenantId);
            TransformationRecord record = records.stream()
                    .filter(r -> r.getSourceFileId().equals(fileId))
                    .findFirst()
                    .orElse(null);
            
            if (record == null || record.getTransformedStoragePath() == null) {
                return ResponseEntity.notFound().build();
            }
            
            // Retrieve transformed file from storage
            InputStream fileStream = storageService.retrieveFile(record.getTransformedStoragePath());
            Resource resource = new InputStreamResource(fileStream);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"transformed_" + fileId + ".xml\"")
                    .contentType(MediaType.APPLICATION_XML)
                    .body(resource);
                    
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/bank-mappings")
    public ResponseEntity<List<Map<String, Object>>> getBankMappings() {
        try {
            String tenantId = TenantContext.getCurrentTenantId();
            List<BankMapping> mappings = bankMappingRepository.findAll().stream()
                    .filter(m -> m.getTenantId().equals(tenantId) && Boolean.TRUE.equals(m.getIsActive()))
                    .collect(Collectors.toList());
            
            List<Map<String, Object>> result = mappings.stream()
                    .map(m -> {
                        Map<String, Object> map = new HashMap<>();
                        map.put("id", m.getId().toString());
                        map.put("bankId", m.getBankId());
                        map.put("version", m.getVersion());
                        return map;
                    })
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}

