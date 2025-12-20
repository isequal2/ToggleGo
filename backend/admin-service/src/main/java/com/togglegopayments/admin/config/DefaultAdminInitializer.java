package com.togglegopayments.admin.config;

import com.togglegopayments.admin.model.ApprovalStatus;
import com.togglegopayments.admin.model.Role;
import com.togglegopayments.admin.model.Tenant;
import com.togglegopayments.admin.model.User;
import com.togglegopayments.admin.repository.TenantRepository;
import com.togglegopayments.admin.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Component
@Profile("dev")
public class DefaultAdminInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DefaultAdminInitializer.class);

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${app.default-tenant-id:default-tenant}")
    private String defaultTenantId;

    @Value("${app.default-admin-email:admin@togglegopayments.com}")
    private String defaultAdminEmail;

    @Value("${app.default-admin-password:[password]}")
    private String defaultAdminPassword;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        logger.info("Initializing default admin account...");

        // Create or get default tenant
        Tenant tenant = tenantRepository.findByTenantId(defaultTenantId)
                .orElseGet(() -> {
                    logger.info("Creating default tenant: {}", defaultTenantId);
                    Tenant newTenant = new Tenant();
                    newTenant.setTenantId(defaultTenantId);
                    newTenant.setName("Default Tenant");
                    newTenant.setDomain("default.togglegopayments.com");
                    newTenant.setContactEmail(defaultAdminEmail);
                    newTenant.setStatus(Tenant.TenantStatus.ACTIVE);
                    newTenant.setSubscriptionPlan(Tenant.BillingPlan.PROFESSIONAL);
                    return tenantRepository.save(newTenant);
                });

        // Ensure tenant is active
        if (tenant.getStatus() != Tenant.TenantStatus.ACTIVE) {
            logger.info("Activating default tenant");
            tenant.setStatus(Tenant.TenantStatus.ACTIVE);
            tenantRepository.save(tenant);
        }

        // Create or get default admin user
        User adminUser = userRepository.findByTenantIdAndEmail(defaultTenantId, defaultAdminEmail)
                .orElseGet(() -> {
                    logger.info("Creating default admin user: {}", defaultAdminEmail);
                    User newUser = new User();
                    newUser.setTenantId(defaultTenantId);
                    newUser.setEmail(defaultAdminEmail);
                    newUser.setFirstName("Admin");
                    newUser.setLastName("User");
                    newUser.setIsActive(true);
                    newUser.setApprovalStatus(ApprovalStatus.APPROVED);
                    newUser.setRoles(Set.of(Role.ADMIN, Role.SUPER_ADMIN));
                    // Set password hash
                    newUser.setPasswordHash(passwordEncoder.encode(defaultAdminPassword));
                    return userRepository.save(newUser);
                });

        // Ensure admin user is active, approved, has all roles, and has password set
        boolean needsUpdate = false;
        if (!adminUser.getIsActive()) {
            adminUser.setIsActive(true);
            needsUpdate = true;
        }
        if (adminUser.getApprovalStatus() != ApprovalStatus.APPROVED) {
            adminUser.setApprovalStatus(ApprovalStatus.APPROVED);
            needsUpdate = true;
        }
        // Ensure user has both ADMIN and SUPER_ADMIN roles
        if (!adminUser.getRoles().contains(Role.ADMIN) || !adminUser.getRoles().contains(Role.SUPER_ADMIN)) {
            adminUser.setRoles(Set.of(Role.ADMIN, Role.SUPER_ADMIN));
            needsUpdate = true;
        }
        // Always ensure password is set correctly (update on every startup to ensure it
        // matches default)
        String newPasswordHash = passwordEncoder.encode(defaultAdminPassword);
        if (adminUser.getPasswordHash() == null || adminUser.getPasswordHash().isEmpty() ||
                !passwordEncoder.matches(defaultAdminPassword, adminUser.getPasswordHash())) {
            adminUser.setPasswordHash(newPasswordHash);
            needsUpdate = true;
            logger.info("Updating default admin user password");
        }
        if (needsUpdate) {
            logger.info("Updating default admin user permissions");
            userRepository.save(adminUser);
        }

        logger.info("Default admin initialized successfully. Email: {}, Tenant: {}",
                defaultAdminEmail, defaultTenantId);
    }
}
