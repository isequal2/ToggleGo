package com.togglegopayments.admin.controller;

import com.togglegopayments.admin.model.Role;
import com.togglegopayments.admin.model.Tenant;
import com.togglegopayments.admin.model.User;
import com.togglegopayments.admin.repository.TenantRepository;
import com.togglegopayments.admin.repository.UserRepository;
import com.togglegopayments.admin.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/tenants")
@Tag(name = "Tenants", description = "Tenant management (Super Admin only)")
public class TenantController {
    
    private final TenantRepository tenantRepository;
    private final AuthService authService;
    private final UserRepository userRepository;
    
    public TenantController(TenantRepository tenantRepository, AuthService authService, UserRepository userRepository) {
        this.tenantRepository = tenantRepository;
        this.authService = authService;
        this.userRepository = userRepository;
    }
    
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "List all tenants (Super Admin only)")
    public ResponseEntity<Page<Map<String, Object>>> listTenants(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Tenant> tenants;
        
        if (status != null) {
            try {
                Tenant.TenantStatus tenantStatus = Tenant.TenantStatus.valueOf(status.toUpperCase());
                tenants = tenantRepository.findAll(pageable);
                // Filter by status (simplified - in production use proper query)
                List<Tenant> filtered = tenants.getContent().stream()
                        .filter(t -> t.getStatus() == tenantStatus)
                        .collect(Collectors.toList());
                // This is simplified - proper implementation would use Specification
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().build();
            }
        }
        
        tenants = tenantRepository.findAll(pageable);
        
        Page<Map<String, Object>> result = tenants.map(tenant -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", tenant.getId().toString());
            map.put("tenantId", tenant.getTenantId());
            map.put("name", tenant.getName());
            map.put("domain", tenant.getDomain() != null ? tenant.getDomain() : "");
            map.put("contactEmail", tenant.getContactEmail());
            map.put("status", tenant.getStatus().name());
            map.put("subscriptionPlan", tenant.getSubscriptionPlan().name());
            map.put("createdAt", tenant.getCreatedAt().toString());
            return map;
        });
        
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/pending-approval")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "List pending approval tenants")
    public ResponseEntity<List<Map<String, Object>>> getPendingApproval() {
        List<Tenant> pending = tenantRepository.findByStatus(Tenant.TenantStatus.PENDING_APPROVAL);
        List<Map<String, Object>> result = pending.stream().map(tenant -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", tenant.getId().toString());
            map.put("tenantId", tenant.getTenantId());
            map.put("name", tenant.getName());
            map.put("domain", tenant.getDomain() != null ? tenant.getDomain() : "");
            map.put("contactEmail", tenant.getContactEmail());
            map.put("contactPhone", tenant.getContactPhone() != null ? tenant.getContactPhone() : "");
            map.put("createdAt", tenant.getCreatedAt().toString());
            
            // Find the pending user for this tenant
            List<User> pendingUsers = userRepository.findAll().stream()
                    .filter(u -> u.getTenantId().equals(tenant.getTenantId()) && 
                                u.getApprovalStatus() == com.togglegopayments.admin.model.ApprovalStatus.PENDING_APPROVAL)
                    .collect(Collectors.toList());
            
            if (!pendingUsers.isEmpty()) {
                User user = pendingUsers.get(0);
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("id", user.getId().toString());
                userInfo.put("email", user.getEmail());
                userInfo.put("firstName", user.getFirstName());
                userInfo.put("lastName", user.getLastName());
                map.put("user", userInfo);
            }
            
            return map;
        }).collect(Collectors.toList());
        
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Get tenant details")
    public ResponseEntity<Map<String, Object>> getTenant(@PathVariable UUID id) {
        return tenantRepository.findById(id)
                .map(tenant -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", tenant.getId().toString());
                    map.put("tenantId", tenant.getTenantId());
                    map.put("name", tenant.getName());
                    map.put("domain", tenant.getDomain() != null ? tenant.getDomain() : "");
                    map.put("contactEmail", tenant.getContactEmail());
                    map.put("contactPhone", tenant.getContactPhone() != null ? tenant.getContactPhone() : "");
                    map.put("status", tenant.getStatus().name());
                    map.put("subscriptionPlan", tenant.getSubscriptionPlan().name());
                    map.put("createdAt", tenant.getCreatedAt().toString());
                    return ResponseEntity.ok(map);
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Approve tenant and assign roles to user")
    public ResponseEntity<Map<String, Object>> approveTenant(
            @PathVariable UUID id,
            @RequestBody(required = false) Map<String, Object> request) {
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));
        
        // Extract roles from request (default to ADMIN if not provided)
        Set<Role> roles = Set.of(Role.ADMIN);
        if (request != null && request.containsKey("roles")) {
            @SuppressWarnings("unchecked")
            List<String> roleStrings = (List<String>) request.get("roles");
            roles = roleStrings.stream()
                    .map(Role::valueOf)
                    .collect(java.util.stream.Collectors.toSet());
        }
        
        authService.approveTenant(tenant.getTenantId(), roles);
        
        return ResponseEntity.ok(Map.of(
                "message", "Tenant and user approved successfully",
                "status", "ACTIVE"
        ));
    }
    
    @PutMapping("/{id}/suspend")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Suspend tenant")
    public ResponseEntity<Map<String, Object>> suspendTenant(@PathVariable UUID id) {
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));
        
        authService.suspendTenant(tenant.getTenantId());
        
        return ResponseEntity.ok(Map.of(
                "message", "Tenant suspended successfully",
                "status", "SUSPENDED"
        ));
    }
    
    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Reject tenant application")
    public ResponseEntity<Map<String, Object>> rejectTenant(@PathVariable UUID id) {
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));
        
        authService.rejectTenant(tenant.getTenantId());
        
        return ResponseEntity.ok(Map.of(
                "message", "Tenant application rejected",
                "status", "INACTIVE"
        ));
    }
    
    @GetMapping("/current")
    @Operation(summary = "Get current tenant")
    public ResponseEntity<Map<String, Object>> getCurrentTenant() {
        try {
            Tenant tenant = authService.getCurrentTenant();
            return ResponseEntity.ok(Map.of(
                    "id", tenant.getId().toString(),
                    "tenantId", tenant.getTenantId(),
                    "name", tenant.getName(),
                    "domain", tenant.getDomain() != null ? tenant.getDomain() : "",
                    "status", tenant.getStatus().name(),
                    "subscriptionPlan", tenant.getSubscriptionPlan().name()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "error", e.getMessage()
            ));
        }
    }
}

