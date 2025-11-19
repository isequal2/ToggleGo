package com.togglegopayments.admin.controller;

import com.togglegopayments.admin.model.Role;
import com.togglegopayments.admin.model.Tenant;
import com.togglegopayments.admin.model.User;
import com.togglegopayments.admin.service.AuthService;
import com.togglegopayments.common.util.TenantContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Authentication and tenant management")
public class AuthController {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    
    private final AuthService authService;
    
    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    
    @PostMapping("/signup")
    @Operation(summary = "Self-service tenant signup")
    public ResponseEntity<Map<String, Object>> signup(@RequestBody SignupRequest request) {
        try {
            Tenant tenant = authService.createTenant(
                    request.companyName(),
                    request.domain(),
                    request.contactEmail(),
                    request.contactPhone()
            );
            
            // Create first admin user
            User user = authService.createUser(
                    tenant.getTenantId(),
                    request.email(),
                    request.firstName(),
                    request.lastName(),
                    request.password(),
                    Role.TENANT_ADMIN
            );
            
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "tenantId", tenant.getTenantId(),
                    "status", tenant.getStatus().name(),
                    "message", "Tenant created successfully. Pending admin approval."
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", e.getMessage()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "error", "Failed to create tenant: " + e.getMessage()
            ));
        }
    }
    
    
    @RequestMapping(value = "/login", method = RequestMethod.POST, consumes = "application/json", produces = "application/json")
    @Operation(summary = "Simple login for development (without Keycloak)")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {
        try {
            String tenantId = TenantContext.getCurrentTenantId();
            logger.info("Login attempt for email: {} with tenant: {}", request.email(), tenantId);
            
            // Try to find user in database
            var userOpt = authService.findUserByEmail(tenantId, request.email());
            
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                Tenant tenant = authService.getTenantById(tenantId);
                
                // Check if user is active
                if (!user.getIsActive()) {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                            "error", "User account is inactive. Please contact administrator."
                    ));
                }
                
                // Check if tenant is active
                if (tenant.getStatus() != Tenant.TenantStatus.ACTIVE) {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                            "error", "Tenant account is not active. Please contact administrator."
                    ));
                }
                
                // Return success with real user data
                return ResponseEntity.ok(Map.of(
                        "token", "dev-token-" + user.getId(),
                        "user", Map.of(
                                "id", user.getId().toString(),
                                "email", user.getEmail(),
                                "firstName", user.getFirstName() != null ? user.getFirstName() : "",
                                "lastName", user.getLastName() != null ? user.getLastName() : "",
                                "roles", user.getRoles().stream().map(Enum::name).toList()
                        ),
                        "tenant", Map.of(
                                "id", tenant.getId().toString(),
                                "tenantId", tenant.getTenantId(),
                                "name", tenant.getName(),
                                "status", tenant.getStatus().name()
                        )
                ));
            } else {
                // User not found - return error with helpful message
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                        "error", "Invalid email or password. Default admin: admin@togglegopayments.com"
                ));
            }
        } catch (IllegalStateException e) {
            // Tenant context not set - use default
            try {
                String tenantId = "default-tenant";
                var userOpt = authService.findUserByEmail(tenantId, request.email());
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    Tenant tenant = authService.getTenantById(tenantId);
                    return ResponseEntity.ok(Map.of(
                            "token", "dev-token-" + user.getId(),
                            "user", Map.of(
                                    "id", user.getId().toString(),
                                    "email", user.getEmail(),
                                    "firstName", user.getFirstName() != null ? user.getFirstName() : "",
                                    "lastName", user.getLastName() != null ? user.getLastName() : "",
                                    "roles", user.getRoles().stream().map(Enum::name).toList()
                            ),
                            "tenant", Map.of(
                                    "id", tenant.getId().toString(),
                                    "tenantId", tenant.getTenantId(),
                                    "name", tenant.getName(),
                                    "status", tenant.getStatus().name()
                            )
                    ));
                }
            } catch (Exception ex) {
                logger.error("Login error (fallback)", ex);
            }
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "error", "Invalid email or password. Default admin: admin@togglegopayments.com"
            ));
        } catch (Exception e) {
            logger.error("Login error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "error", "Login failed: " + e.getMessage()
            ));
        }
    }
    
    @GetMapping("/current-user")
    @Operation(summary = "Get current user information")
    public ResponseEntity<Map<String, Object>> getCurrentUser() {
        try {
            // For development: try to get from tenant context or use default
            String tenantId = TenantContext.getCurrentTenantId();
            
            // Try to get user from context, or use a default for development
            try {
                User user = authService.getCurrentUser();
                return ResponseEntity.ok(Map.of(
                        "id", user.getId().toString(),
                        "email", user.getEmail(),
                        "firstName", user.getFirstName() != null ? user.getFirstName() : "",
                        "lastName", user.getLastName() != null ? user.getLastName() : "",
                        "roles", user.getRoles().stream().map(Enum::name).toList()
                ));
            } catch (Exception e) {
                // For development: return a mock user if no JWT
                return ResponseEntity.ok(Map.of(
                        "id", "dev-user-id",
                        "email", "admin@example.com",
                        "firstName", "Admin",
                        "lastName", "User",
                        "roles", List.of("TENANT_ADMIN")
                ));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "error", e.getMessage()
            ));
        }
    }
    
    @GetMapping("/current-tenant")
    @Operation(summary = "Get current tenant information")
    public ResponseEntity<Map<String, Object>> getCurrentTenant() {
        try {
            // For development: try to get from context or use default
            Tenant tenant = authService.getCurrentTenant();
            return ResponseEntity.ok(Map.of(
                    "id", tenant.getId().toString(),
                    "tenantId", tenant.getTenantId(),
                    "name", tenant.getName(),
                    "status", tenant.getStatus().name(),
                    "subscriptionPlan", tenant.getSubscriptionPlan().name(),
                    "domain", tenant.getDomain() != null ? tenant.getDomain() : ""
            ));
        } catch (Exception e) {
            // For development: return default tenant
            return ResponseEntity.ok(Map.of(
                    "id", "dev-tenant-id",
                    "tenantId", "default-tenant",
                    "name", "Development Tenant",
                    "status", "ACTIVE",
                    "subscriptionPlan", "PROFESSIONAL",
                    "domain", "dev.example.com"
            ));
        }
    }
    
    public record SignupRequest(
            String companyName,
            String domain,
            String contactEmail,
            String contactPhone,
            String email,
            String firstName,
            String lastName,
            String password
    ) {}
    
    public record LoginRequest(String email, String password) {}
}

