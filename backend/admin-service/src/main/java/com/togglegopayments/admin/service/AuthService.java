package com.togglegopayments.admin.service;

import com.togglegopayments.admin.model.ApprovalStatus;
import com.togglegopayments.admin.model.Role;
import com.togglegopayments.admin.model.Tenant;
import com.togglegopayments.admin.model.User;
import com.togglegopayments.admin.repository.TenantRepository;
import com.togglegopayments.admin.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import com.togglegopayments.common.util.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private KeycloakService keycloakService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional
    public Tenant createTenant(String name, String domain, String contactEmail, String contactPhone) {
        // Check if domain or email already exists
        if (tenantRepository.existsByDomain(domain)) {
            throw new IllegalArgumentException("Domain already exists: " + domain);
        }
        if (tenantRepository.existsByContactEmail(contactEmail)) {
            throw new IllegalArgumentException("Email already exists: " + contactEmail);
        }

        // Create tenant with PENDING_APPROVAL status
        Tenant tenant = new Tenant();
        tenant.setTenantId(UUID.randomUUID().toString());
        tenant.setName(name);
        tenant.setDomain(domain);
        tenant.setContactEmail(contactEmail);
        tenant.setContactPhone(contactPhone);
        tenant.setStatus(Tenant.TenantStatus.PENDING_APPROVAL);

        tenant = tenantRepository.save(tenant);

        // Create Keycloak realm for tenant
        try {
            String realmName = "tenant-" + tenant.getId().toString().replace("-", "");
            String realmId = keycloakService.createRealm(realmName, name);
            tenant.setKeycloakRealmId(realmId);
            tenantRepository.save(tenant);
        } catch (Exception e) {
            logger.error("Failed to create Keycloak realm for tenant: {}", tenant.getId(), e);
            // Continue without Keycloak realm for now
        }

        logger.info("Created tenant: {} with status: {}", tenant.getId(), tenant.getStatus());
        return tenant;
    }

    @Transactional
    public User createUser(String tenantId, String email, String firstName, String lastName, String password,
            Role initialRole) {
        Tenant tenant = tenantRepository.findByTenantId(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found: " + tenantId));

        if (userRepository.existsByTenantIdAndEmail(tenantId, email)) {
            throw new IllegalArgumentException("User already exists: " + email);
        }

        // Create user in Keycloak (skip if Keycloak not available for development)
        String keycloakUserId = null;
        if (tenant.getKeycloakRealmId() != null && initialRole != null) {
            try {
                keycloakUserId = keycloakService.createUser(
                        tenant.getKeycloakRealmId(),
                        email,
                        firstName,
                        lastName,
                        password);

                // Assign role in Keycloak only if role is provided
                keycloakService.assignRole(tenant.getKeycloakRealmId(), keycloakUserId, initialRole.name());
            } catch (Exception e) {
                logger.warn("Failed to create user in Keycloak (continuing without Keycloak for development): {}",
                        email, e);
                // Don't throw - allow user creation without Keycloak for development
            }
        }

        // Create user in database
        User user = new User();
        user.setTenantId(tenantId);
        user.setEmail(email);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setKeycloakUserId(keycloakUserId);
        // Hash password for development mode (when Keycloak is not available)
        if (password != null && !password.isEmpty()) {
            user.setPasswordHash(passwordEncoder.encode(password));
        }
        user.setIsActive(true);
        user.setApprovalStatus(ApprovalStatus.APPROVED); // Admin-created users are auto-approved
        if (initialRole != null) {
            user.addRole(initialRole);
        }

        user = userRepository.save(user);
        logger.info("Created user: {} for tenant: {}", email, tenantId);
        return user;
    }

    @Transactional
    public User createUser(String tenantId, String email, String firstName, String lastName, String password,
            Role initialRole, ApprovalStatus approvalStatus, boolean isActive) {
        Tenant tenant = tenantRepository.findByTenantId(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found: " + tenantId));

        if (userRepository.existsByTenantIdAndEmail(tenantId, email)) {
            throw new IllegalArgumentException("User already exists: " + email);
        }

        // Create user in Keycloak (skip if Keycloak not available for development)
        String keycloakUserId = null;
        if (tenant.getKeycloakRealmId() != null && initialRole != null) {
            try {
                keycloakUserId = keycloakService.createUser(
                        tenant.getKeycloakRealmId(),
                        email,
                        firstName,
                        lastName,
                        password);

                // Assign role in Keycloak only if role is provided
                keycloakService.assignRole(tenant.getKeycloakRealmId(), keycloakUserId, initialRole.name());
            } catch (Exception e) {
                logger.warn("Failed to create user in Keycloak (continuing without Keycloak for development): {}",
                        email, e);
                // Don't throw - allow user creation without Keycloak for development
            }
        }

        // Create user in database
        User user = new User();
        user.setTenantId(tenantId);
        user.setEmail(email);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setKeycloakUserId(keycloakUserId);
        // Hash password for development mode (when Keycloak is not available)
        if (password != null && !password.isEmpty()) {
            user.setPasswordHash(passwordEncoder.encode(password));
        }
        user.setIsActive(isActive);
        user.setApprovalStatus(approvalStatus);
        // Only add role if provided (for signup, role will be assigned during approval)
        if (initialRole != null) {
            user.addRole(initialRole);
        }

        user = userRepository.save(user);
        logger.info("Created user: {} for tenant: {} with approval status: {}", email, tenantId, approvalStatus);
        return user;
    }

    public Tenant getCurrentTenant() {
        String tenantId = getCurrentTenantId();
        return tenantRepository.findByTenantId(tenantId)
                .orElseThrow(() -> new IllegalStateException("Tenant not found: " + tenantId));
    }

    public User getCurrentUser() {
        String tenantId = getCurrentTenantId();
        String email = getCurrentUserEmail();

        return userRepository.findByTenantIdAndEmail(tenantId, email)
                .orElseThrow(() -> new IllegalStateException("User not found: " + email));
    }

    public String getCurrentTenantId() {
        try {
            var authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
                String tenantId = jwt.getClaimAsString("tenant_id");
                if (tenantId != null && !tenantId.isBlank()) {
                    return tenantId;
                }
            }
        } catch (Exception e) {
            logger.debug("Failed to extract tenant ID from JWT", e);
        }

        // Fallback for development mode or when TenantContext is manually set
        try {
            return TenantContext.getCurrentTenantId();
        } catch (Exception e) {
            throw new IllegalStateException("No tenant ID found in context or JWT", e);
        }
    }

    public String getCurrentUserEmail() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new IllegalStateException("No authentication found");
        }

        if (authentication.getPrincipal() instanceof Jwt jwt) {
            return jwt.getClaimAsString("email");
        } else if (authentication.getPrincipal() instanceof String email) {
            return email;
        }

        throw new IllegalStateException("No email found in authentication principal");
    }

    public Optional<User> getUserByKeycloakId(String keycloakUserId) {
        return userRepository.findByKeycloakUserId(keycloakUserId);
    }

    @Transactional
    public void approveTenant(String tenantId, Set<Role> userRoles) {
        Tenant tenant = tenantRepository.findByTenantId(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found: " + tenantId));

        tenant.setStatus(Tenant.TenantStatus.ACTIVE);
        tenantRepository.save(tenant);

        // Find and approve the user who signed up for this tenant
        // The user should be the one with PENDING_APPROVAL status in this tenant
        List<User> pendingUsers = userRepository.findAll().stream()
                .filter(u -> u.getTenantId().equals(tenantId) &&
                        u.getApprovalStatus() == ApprovalStatus.PENDING_APPROVAL)
                .collect(Collectors.toList());

        if (!pendingUsers.isEmpty()) {
            // Approve the first pending user (the one who signed up)
            User user = pendingUsers.get(0);
            user.setApprovalStatus(ApprovalStatus.APPROVED);
            user.setIsActive(true);

            // Assign roles chosen by superadmin
            if (userRoles != null && !userRoles.isEmpty()) {
                user.setRoles(userRoles);
            } else {
                // Default to ADMIN if no roles specified
                user.setRoles(Set.of(Role.ADMIN));
            }

            userRepository.save(user);
            logger.info("Approved tenant: {} and user: {} with roles: {}", tenantId, user.getEmail(), userRoles);
        } else {
            logger.warn("No pending users found for tenant: {}", tenantId);
        }

        logger.info("Approved tenant: {}", tenantId);
    }

    @Transactional
    public void suspendTenant(String tenantId) {
        Tenant tenant = tenantRepository.findByTenantId(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found: " + tenantId));

        tenant.setStatus(Tenant.TenantStatus.SUSPENDED);
        tenantRepository.save(tenant);
        logger.info("Suspended tenant: {}", tenantId);
    }

    @Transactional
    public void rejectTenant(String tenantId) {
        Tenant tenant = tenantRepository.findByTenantId(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found: " + tenantId));

        tenant.setStatus(Tenant.TenantStatus.INACTIVE);
        tenantRepository.save(tenant);
        logger.info("Rejected tenant: {}", tenantId);
    }

    public Optional<User> findUserByEmail(String tenantId, String email) {
        return userRepository.findByTenantIdAndEmail(tenantId, email);
    }

    public Tenant getTenantById(String tenantId) {
        return tenantRepository.findByTenantId(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found: " + tenantId));
    }

    public Optional<Tenant> findTenantByDomain(String domain) {
        return tenantRepository.findByDomain(domain);
    }

    public boolean verifyPassword(User user, String rawPassword) {
        if (user.getPasswordHash() == null || user.getPasswordHash().isEmpty()) {
            // If no password hash, check Keycloak (for production)
            // For development, return false if no password is set
            return false;
        }
        return passwordEncoder.matches(rawPassword, user.getPasswordHash());
    }
}
