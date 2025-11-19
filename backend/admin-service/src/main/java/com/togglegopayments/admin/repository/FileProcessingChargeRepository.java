package com.togglegopayments.admin.repository;

import com.togglegopayments.admin.model.FileProcessingCharge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface FileProcessingChargeRepository extends JpaRepository<FileProcessingCharge, UUID> {
    
    List<FileProcessingCharge> findByTenantIdAndChargeMonthAndChargeYear(String tenantId, Integer month, Integer year);
    
    long countByTenantIdAndChargeMonthAndChargeYear(String tenantId, Integer month, Integer year);
}

