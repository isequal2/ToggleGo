package com.togglegopayments.audit.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.togglegopayments.audit.model.AuditLog;
import com.togglegopayments.audit.repository.AuditLogRepository;
import com.togglegopayments.common.util.TenantContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AuditService {
    
    private static final Logger logger = LoggerFactory.getLogger(AuditService.class);
    
    @Autowired
    private AuditLogRepository repository;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Transactional
    public void logAction(AuditLog.ActionType actionType, String entityType, String entityId, 
                         String userId, Object details, AuditLog.Result result) {
        try {
            String tenantId = TenantContext.getCurrentTenantId();
            
            AuditLog log = new AuditLog();
            log.setTenantId(tenantId);
            log.setActionType(actionType);
            log.setEntityType(entityType);
            log.setEntityId(entityId);
            log.setUserId(userId);
            log.setTimestamp(Instant.now());
            log.setResult(result);
            
            if (details != null) {
                try {
                    log.setActionDetails(objectMapper.writeValueAsString(details));
                } catch (Exception e) {
                    log.setActionDetails(details.toString());
                }
            }
            
            repository.save(log);
            logger.debug("Audit log created: {} - {}", actionType, entityId);
            
        } catch (Exception e) {
            logger.error("Failed to create audit log", e);
            // Don't throw - audit failures shouldn't break the main flow
        }
    }
    
    public void logMappingChange(String mappingId, String userId, AuditLog.ActionType actionType, Object details) {
        logAction(actionType, "BankMapping", mappingId, userId, details, AuditLog.Result.SUCCESS);
    }
    
    public void logFileProcessing(String fileId, AuditLog.ActionType actionType, Object details, AuditLog.Result result) {
        logAction(actionType, "PaymentFile", fileId, null, details, result);
    }
}

