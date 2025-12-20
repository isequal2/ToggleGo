package com.togglegopayments.transform.repository;

import com.togglegopayments.transform.model.BankMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BankMappingRepository extends JpaRepository<BankMapping, UUID>, JpaSpecificationExecutor<BankMapping> {

    Optional<BankMapping> findByTenantIdAndBankIdAndVersionAndIsActiveTrue(String tenantId, String bankId,
            Integer version);

    Optional<BankMapping> findByTenantIdAndBankIdAndVersion(String tenantId, String bankId, Integer version);

    List<BankMapping> findByTenantIdAndBankId(String tenantId, String bankId);

    List<BankMapping> findByTenantId(String tenantId);

    Optional<BankMapping> findFirstByTenantIdAndBankIdAndIsActiveTrueOrderByVersionDesc(String tenantId, String bankId);
}
