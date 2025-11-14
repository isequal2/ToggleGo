package com.togglegopayments.reconcile.service;

import com.togglegopayments.common.util.TenantContext;
import com.togglegopayments.reconcile.model.ReconciliationRecord;
import com.togglegopayments.reconcile.repository.ReconciliationRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ReconcileService {
    
    private static final Logger logger = LoggerFactory.getLogger(ReconcileService.class);
    
    @Autowired
    private ReconciliationRecordRepository repository;
    
    @Transactional
    public void reconcilePayment(String originalFileId, String ackFileId, Map<String, Object> ackData) {
        String tenantId = TenantContext.getCurrentTenantId();
        
        // Extract payment references from acknowledgment
        List<Map<String, Object>> transactions = extractTransactions(ackData);
        
        for (Map<String, Object> transaction : transactions) {
            String endToEndId = (String) transaction.get("endToEndId");
            BigDecimal actualAmount = parseAmount(transaction.get("amount"));
            
            // Match with original payment
            ReconciliationRecord record = new ReconciliationRecord();
            record.setTenantId(tenantId);
            record.setOriginalFileId(UUID.fromString(originalFileId));
            record.setAckFileId(UUID.fromString(ackFileId));
            record.setEndToEndId(endToEndId);
            record.setActualAmount(actualAmount);
            
            // In production, would fetch expected amount from original payment
            BigDecimal expectedAmount = actualAmount; // Simplified
            record.setExpectedAmount(expectedAmount);
            
            // Determine match status
            if (expectedAmount.compareTo(actualAmount) == 0) {
                record.setStatus(ReconciliationRecord.ReconciliationStatus.MATCHED);
                record.setMatchType(ReconciliationRecord.MatchType.EXACT);
            } else {
                record.setStatus(ReconciliationRecord.ReconciliationStatus.MISMATCH);
                record.setMatchType(ReconciliationRecord.MatchType.PARTIAL);
                record.setExceptionReason("Amount mismatch: expected " + expectedAmount + ", actual " + actualAmount);
            }
            
            repository.save(record);
            logger.info("Reconciled payment: {} - Status: {}", endToEndId, record.getStatus());
        }
    }
    
    private List<Map<String, Object>> extractTransactions(Map<String, Object> ackData) {
        // Simplified - in production would parse XML and extract transaction details
        return List.of();
    }
    
    private BigDecimal parseAmount(Object amount) {
        if (amount instanceof Number) {
            return BigDecimal.valueOf(((Number) amount).doubleValue());
        }
        if (amount instanceof String) {
            return new BigDecimal((String) amount);
        }
        return BigDecimal.ZERO;
    }
}

