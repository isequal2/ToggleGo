package com.togglegopayments.audit.repository;

import com.togglegopayments.audit.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {
    
    List<AuditLog> findByTenantIdAndActionType(String tenantId, AuditLog.ActionType actionType);
    
    List<AuditLog> findByTenantIdAndTimestampBetween(String tenantId, Instant start, Instant end);
}

