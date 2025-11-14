package com.togglegopayments.ack.repository;

import com.togglegopayments.ack.model.AcknowledgmentFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AcknowledgmentFileRepository extends JpaRepository<AcknowledgmentFile, UUID> {
    
    List<AcknowledgmentFile> findByTenantIdAndStatus(String tenantId, AcknowledgmentFile.ProcessStatus status);
}

