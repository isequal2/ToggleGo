package com.togglegopayments.admin.repository;

import com.togglegopayments.admin.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID>, JpaSpecificationExecutor<User> {

    Optional<User> findByTenantIdAndEmail(String tenantId, String email);

    Optional<User> findByEmail(String email);

    Optional<User> findByKeycloakUserId(String keycloakUserId);

    Optional<User> findByTenantIdAndId(String tenantId, UUID id);

    boolean existsByTenantIdAndEmail(String tenantId, String email);
}
