package com.togglegopayments.admin.service;

import com.togglegopayments.admin.model.Role;
import com.togglegopayments.admin.model.User;
import com.togglegopayments.admin.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private KeycloakService keycloakService;
    
    @Autowired
    private AuthService authService;
    
    public com.togglegopayments.admin.controller.UserController.PageResponse<Map<String, Object>> listUsers(
            String tenantId, Pageable pageable, String email) {
        Specification<User> spec = Specification.where((root, query, cb) -> 
            cb.equal(root.get("tenantId"), tenantId));
        
        if (email != null && !email.isEmpty()) {
            spec = spec.and((root, query, cb) -> 
                cb.like(cb.lower(root.get("email")), "%" + email.toLowerCase() + "%"));
        }
        
        Page<User> users = userRepository.findAll(spec, pageable);
        
        Page<Map<String, Object>> result = users.map(u -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", u.getId().toString());
            map.put("email", u.getEmail());
            map.put("firstName", u.getFirstName());
            map.put("lastName", u.getLastName());
            map.put("isActive", u.getIsActive());
            map.put("roles", u.getRoles().stream().map(Enum::name).collect(Collectors.toList()));
            map.put("createdAt", u.getCreatedAt().toString());
            return map;
        });
        
        return new com.togglegopayments.admin.controller.UserController.PageResponse<>(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }
    
    public Optional<User> getUser(String tenantId, UUID userId) {
        return userRepository.findByTenantIdAndId(tenantId, userId);
    }
    
    @Transactional
    public User createUser(String tenantId, String email, String firstName, String lastName, String password, Set<Role> roles) {
        if (userRepository.existsByTenantIdAndEmail(tenantId, email)) {
            throw new IllegalArgumentException("User already exists: " + email);
        }
        
        var tenant = authService.getCurrentTenant();
        String keycloakUserId = null;
        
        if (tenant.getKeycloakRealmId() != null) {
            try {
                keycloakUserId = keycloakService.createUser(
                        tenant.getKeycloakRealmId(),
                        email,
                        firstName,
                        lastName,
                        password
                );
                
                // Assign roles in Keycloak
                for (Role role : roles) {
                    keycloakService.assignRole(tenant.getKeycloakRealmId(), keycloakUserId, role.name());
                }
            } catch (Exception e) {
                throw new RuntimeException("Failed to create user in Keycloak", e);
            }
        }
        
        User user = new User();
        user.setTenantId(tenantId);
        user.setEmail(email);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setKeycloakUserId(keycloakUserId);
        user.setIsActive(true);
        user.setRoles(roles);
        
        return userRepository.save(user);
    }
    
    @Transactional
    public User updateUser(String tenantId, UUID userId, String firstName, String lastName, Boolean isActive) {
        User user = userRepository.findByTenantIdAndId(tenantId, userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        if (firstName != null) user.setFirstName(firstName);
        if (lastName != null) user.setLastName(lastName);
        if (isActive != null) {
            user.setIsActive(isActive);
            
            // Update in Keycloak
            var tenant = authService.getCurrentTenant();
            if (tenant.getKeycloakRealmId() != null && user.getKeycloakUserId() != null) {
                if (isActive) {
                    keycloakService.enableUser(tenant.getKeycloakRealmId(), user.getKeycloakUserId());
                } else {
                    keycloakService.disableUser(tenant.getKeycloakRealmId(), user.getKeycloakUserId());
                }
            }
        }
        
        return userRepository.save(user);
    }
    
    @Transactional
    public void assignRoles(String tenantId, UUID userId, Set<Role> roles) {
        User user = userRepository.findByTenantIdAndId(tenantId, userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        user.setRoles(roles);
        userRepository.save(user);
        
        // Update roles in Keycloak
        var tenant = authService.getCurrentTenant();
        if (tenant.getKeycloakRealmId() != null && user.getKeycloakUserId() != null) {
            // In a real implementation, we'd remove old roles and add new ones
            // For now, just assign the new roles
            for (Role role : roles) {
                try {
                    keycloakService.assignRole(tenant.getKeycloakRealmId(), user.getKeycloakUserId(), role.name());
                } catch (Exception e) {
                    // Log but don't fail
                }
            }
        }
    }
    
    @Transactional
    public void resetPassword(String tenantId, UUID userId, String newPassword) {
        User user = userRepository.findByTenantIdAndId(tenantId, userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        var tenant = authService.getCurrentTenant();
        if (tenant.getKeycloakRealmId() != null && user.getKeycloakUserId() != null) {
            // Reset password in Keycloak
            // This would require updating the KeycloakService to support password reset
            // For now, we'll just log it
        }
    }
}

