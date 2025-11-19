package com.togglegopayments.admin.config;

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
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Component
public class DefaultAdminInitializer implements CommandLineRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(DefaultAdminInitializer.class);
    
    @Autowired
    private TenantRepository tenantRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Value("${app.default-tenant-id:default-tenant}")
    private String defaultTenantId;
    
    @Value("${app.default-admin-email:admin@togglegopayments.com}")
    private String defaultAdminEmail;
    
    @Value("${app.default-admin-password:admin123}")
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
                    newUser.setRoles(Set.of(Role.TENANT_ADMIN, Role.ADMIN));
                    return userRepository.save(newUser);
                });
        
        // Ensure admin user is active and has all roles
        boolean needsUpdate = false;
        if (!adminUser.getIsActive()) {
            adminUser.setIsActive(true);
            needsUpdate = true;
        }
        if (!adminUser.getRoles().contains(Role.TENANT_ADMIN) || !adminUser.getRoles().contains(Role.ADMIN)) {
            adminUser.setRoles(Set.of(Role.TENANT_ADMIN, Role.ADMIN));
            needsUpdate = true;
        }
        if (needsUpdate) {
            logger.info("Updating default admin user permissions");
            userRepository.save(adminUser);
        }
        
        logger.info("Default admin initialized successfully. Email: {}, Tenant: {}", 
                defaultAdminEmail, defaultTenantId);
    }
}

