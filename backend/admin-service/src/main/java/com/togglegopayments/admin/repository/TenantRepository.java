package com.togglegopayments.admin.repository;

import com.togglegopayments.admin.model.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TenantRepository extends JpaRepository<Tenant, UUID> {
    
    Optional<Tenant> findByTenantId(String tenantId);
    
    Optional<Tenant> findByDomain(String domain);
    
    List<Tenant> findByStatus(Tenant.TenantStatus status);
    
    boolean existsByDomain(String domain);
    
    boolean existsByContactEmail(String email);
}

