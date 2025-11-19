package com.togglegopayments.admin.repository;

import com.togglegopayments.admin.model.BankProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface BankProfileRepository extends JpaRepository<BankProfile, UUID>, JpaSpecificationExecutor<BankProfile> {
    
    Optional<BankProfile> findByTenantIdAndBankId(String tenantId, String bankId);
}

