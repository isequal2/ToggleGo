package com.togglegopayments.admin.repository;

import com.togglegopayments.admin.model.UsageRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface UsageRecordRepository extends JpaRepository<UsageRecord, UUID> {
    
    List<UsageRecord> findByTenantIdAndRecordDateBetween(String tenantId, LocalDate startDate, LocalDate endDate);
    
    long countByTenantIdAndUsageTypeAndRecordDateBetween(
            String tenantId, 
            UsageRecord.UsageType usageType, 
            LocalDate startDate, 
            LocalDate endDate
    );
}

