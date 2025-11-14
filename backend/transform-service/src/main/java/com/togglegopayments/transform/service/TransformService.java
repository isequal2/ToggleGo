package com.togglegopayments.transform.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.togglegopayments.common.event.EventPublisher;
import com.togglegopayments.common.event.EventType;
import com.togglegopayments.common.util.TenantContext;
import com.togglegopayments.transform.model.BankMapping;
import com.togglegopayments.transform.repository.BankMappingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class TransformService {
    
    private static final Logger logger = LoggerFactory.getLogger(TransformService.class);
    
    @Autowired
    private BankMappingRepository mappingRepository;
    
    @Autowired
    private EventPublisher eventPublisher;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public TransformResult transform(String fileId, String storagePath, String bankId, Integer mappingVersion) {
        String tenantId = TenantContext.getCurrentTenantId();
        
        try {
            // Load mapping
            Optional<BankMapping> mappingOpt;
            if (mappingVersion != null) {
                mappingOpt = mappingRepository.findByTenantIdAndBankIdAndVersionAndIsActiveTrue(tenantId, bankId, mappingVersion);
            } else {
                mappingOpt = mappingRepository.findFirstByTenantIdAndBankIdAndIsActiveTrueOrderByVersionDesc(tenantId, bankId);
            }
            
            if (mappingOpt.isEmpty()) {
                return TransformResult.failure("No active mapping found for bank: " + bankId);
            }
            
            BankMapping mapping = mappingOpt.get();
            
            // Parse mapping definition (JSON)
            Map<String, Object> mappingDef = objectMapper.readValue(mapping.getMappingDefinition(), Map.class);
            
            // Apply transformation (simplified - would parse canonical XML and apply mapping)
            String transformedContent = applyMapping(mappingDef, storagePath);
            
            // Store transformed file (would use StorageService in production)
            String transformedPath = "transformed/" + tenantId + "/" + fileId + "_" + bankId + ".xml";
            
            Map<String, Object> eventPayload = new HashMap<>();
            eventPayload.put("fileId", fileId);
            eventPayload.put("originalPath", storagePath);
            eventPayload.put("transformedPath", transformedPath);
            eventPayload.put("bankId", bankId);
            eventPayload.put("mappingVersion", mapping.getVersion());
            
            eventPublisher.publish(EventType.TRANSFORM_SUCCESS, tenantId, eventPayload);
            
            return TransformResult.success(transformedPath, transformedContent);
            
        } catch (Exception e) {
            logger.error("Transform error", e);
            return TransformResult.failure("Transform error: " + e.getMessage());
        }
    }
    
    private String applyMapping(Map<String, Object> mappingDef, String storagePath) {
        // Simplified transformation - in production would:
        // 1. Parse canonical XML from storage
        // 2. Apply field mappings
        // 3. Generate bank-specific XML format
        // 4. Return transformed content
        
        return "<?xml version=\"1.0\"?><BankPaymentFile><!-- Transformed content --></BankPaymentFile>";
    }
    
    public static class TransformResult {
        private final boolean success;
        private final String transformedPath;
        private final String transformedContent;
        private final String errorMessage;
        
        private TransformResult(boolean success, String transformedPath, String transformedContent, String errorMessage) {
            this.success = success;
            this.transformedPath = transformedPath;
            this.transformedContent = transformedContent;
            this.errorMessage = errorMessage;
        }
        
        public static TransformResult success(String transformedPath, String transformedContent) {
            return new TransformResult(true, transformedPath, transformedContent, null);
        }
        
        public static TransformResult failure(String errorMessage) {
            return new TransformResult(false, null, null, errorMessage);
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public String getTransformedPath() {
            return transformedPath;
        }
        
        public String getTransformedContent() {
            return transformedContent;
        }
        
        public String getErrorMessage() {
            return errorMessage;
        }
    }
}

