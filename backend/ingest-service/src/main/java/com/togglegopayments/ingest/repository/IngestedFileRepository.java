package com.togglegopayments.ingest.repository;

import com.togglegopayments.ingest.model.IngestedFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface IngestedFileRepository
        extends JpaRepository<IngestedFile, UUID>, JpaSpecificationExecutor<IngestedFile> {

    Optional<IngestedFile> findByTenantIdAndFileHash(String tenantId, String fileHash);

    List<IngestedFile> findByTenantIdOrderByCreatedAtDesc(String tenantId);

    List<IngestedFile> findByTenantId(String tenantId);
}
