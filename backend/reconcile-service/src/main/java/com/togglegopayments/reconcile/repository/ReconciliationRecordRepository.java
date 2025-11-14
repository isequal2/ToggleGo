package com.togglegopayments.reconcile.repository;

import com.togglegopayments.reconcile.model.ReconciliationRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ReconciliationRecordRepository extends JpaRepository<ReconciliationRecord, UUID> {
    
    List<ReconciliationRecord> findByTenantIdAndStatus(String tenantId, ReconciliationRecord.ReconciliationStatus status);
    
    List<ReconciliationRecord> findByTenantIdAndOriginalFileId(String tenantId, UUID originalFileId);
}

