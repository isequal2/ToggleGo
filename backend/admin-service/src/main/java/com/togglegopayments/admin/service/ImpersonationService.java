package com.togglegopayments.admin.service;

import com.togglegopayments.admin.model.Role;
import com.togglegopayments.admin.model.Tenant;
import com.togglegopayments.admin.model.User;
import com.togglegopayments.admin.repository.TenantRepository;
import com.togglegopayments.admin.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
public class ImpersonationService {

        private static final Logger logger = LoggerFactory.getLogger(ImpersonationService.class);

        @Autowired
        private UserRepository userRepository;

        @Autowired
        private TenantRepository tenantRepository;

        @Autowired
        private AuthService authService;

        /**
         * Impersonate a user. Only SUPER_ADMIN can impersonate.
         * Returns impersonation context with user and tenant information.
         */
        @Transactional
        public Map<String, Object> impersonateUser(String userId, String tenantId) {
                // Get current user (must be SUPER_ADMIN)
                User currentUser = authService.getCurrentUser();
                String currentTenantId = authService.getCurrentTenantId();

                // Verify current user is SUPER_ADMIN
                if (!currentUser.getRoles().contains(Role.SUPER_ADMIN)) {
                        throw new IllegalStateException("Only SUPER_ADMIN can impersonate users");
                }

                // Find target user
                User targetUser = userRepository.findById(UUID.fromString(userId))
                                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

                // If tenantId is provided, verify it matches
                if (tenantId != null && !tenantId.isEmpty() && !targetUser.getTenantId().equals(tenantId)) {
                        throw new IllegalArgumentException(
                                        "User " + userId + " does not belong to tenant: " + tenantId);
                }

                // Get target tenant
                Tenant targetTenant = tenantRepository.findByTenantId(targetUser.getTenantId())
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Tenant not found: " + targetUser.getTenantId()));

                // Verify target user is approved and active
                if (!targetUser.getIsActive()) {
                        throw new IllegalStateException("Cannot impersonate inactive user");
                }

                logger.info("Superadmin {} impersonating user {} in tenant {}",
                                currentUser.getEmail(), targetUser.getEmail(), targetTenant.getTenantId());

                // Return impersonation context
                return Map.of(
                                "impersonatedUser", Map.of(
                                                "id", targetUser.getId().toString(),
                                                "email", targetUser.getEmail(),
                                                "firstName",
                                                targetUser.getFirstName() != null ? targetUser.getFirstName() : "",
                                                "lastName",
                                                targetUser.getLastName() != null ? targetUser.getLastName() : "",
                                                "roles", targetUser.getRoles().stream().map(Enum::name).toList()),
                                "impersonatedTenant", Map.of(
                                                "id", targetTenant.getId().toString(),
                                                "tenantId", targetTenant.getTenantId(),
                                                "name", targetTenant.getName(),
                                                "status", targetTenant.getStatus().name()),
                                "originalUser", Map.of(
                                                "id", currentUser.getId().toString(),
                                                "email", currentUser.getEmail(),
                                                "roles", currentUser.getRoles().stream().map(Enum::name).toList()),
                                "originalTenantId", currentTenantId);
        }
}
