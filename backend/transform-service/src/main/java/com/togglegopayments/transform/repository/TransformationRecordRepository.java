package com.togglegopayments.transform.repository;

import com.togglegopayments.transform.model.TransformationRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TransformationRecordRepository extends JpaRepository<TransformationRecord, UUID>, JpaSpecificationExecutor<TransformationRecord> {
    
    List<TransformationRecord> findByTenantIdOrderByCreatedAtDesc(String tenantId);
    
    Page<TransformationRecord> findByTenantId(String tenantId, Pageable pageable);
}

