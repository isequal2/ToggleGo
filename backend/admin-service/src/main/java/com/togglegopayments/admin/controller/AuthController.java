package com.togglegopayments.admin.controller;

import com.togglegopayments.admin.model.ApprovalStatus;
import com.togglegopayments.admin.model.Role;
import com.togglegopayments.admin.model.Tenant;
import com.togglegopayments.admin.model.User;
import com.togglegopayments.admin.service.AuthService;
import com.togglegopayments.admin.service.ImpersonationService;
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

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Authentication and tenant management")
public class AuthController {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    
    private final AuthService authService;
    private final ImpersonationService impersonationService;
    
    public AuthController(AuthService authService, ImpersonationService impersonationService) {
        this.authService = authService;
        this.impersonationService = impersonationService;
    }
    
    @PostMapping("/signup")
    @Operation(summary = "Self-service tenant signup")
    public ResponseEntity<Map<String, Object>> signup(@RequestBody SignupRequest request) {
        try {
            // Create tenant with company name as tenant name, tenantId auto-generated
            Tenant tenant = authService.createTenant(
                    request.companyName(), // Company name becomes tenant name
                    request.domain(),
                    request.contactEmail(), // Contact email
                    request.contactPhone()
            );
            
            // Create user with PENDING_APPROVAL status (no roles assigned yet)
            // Superadmin will assign roles during approval
            User user = authService.createUser(
                    tenant.getTenantId(),
                    request.email(), // User's email (same as contactEmail from frontend)
                    request.firstName(),
                    request.lastName(),
                    request.password(),
                    null, // No initial role - superadmin will assign during approval
                    ApprovalStatus.PENDING_APPROVAL,
                    false // Not active until approved
            );
            
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "tenantId", tenant.getTenantId(),
                    "userId", user.getId().toString(),
                    "status", tenant.getStatus().name(),
                    "message", "Account created successfully. Pending superadmin approval."
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", e.getMessage()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "error", "Failed to create account: " + e.getMessage()
            ));
        }
    }
    
    @PostMapping("/signup-user")
    @Operation(summary = "User signup within existing tenant")
    public ResponseEntity<Map<String, Object>> signupUser(@RequestBody UserSignupRequest request) {
        try {
            // Find tenant by domain or tenantId
            Tenant tenant;
            if (request.tenantId() != null && !request.tenantId().isEmpty()) {
                tenant = authService.getTenantById(request.tenantId());
            } else if (request.domain() != null && !request.domain().isEmpty()) {
                tenant = authService.findTenantByDomain(request.domain())
                        .orElseThrow(() -> new IllegalArgumentException("Tenant not found with domain: " + request.domain()));
            } else {
                return ResponseEntity.badRequest().body(Map.of(
                        "error", "Either tenantId or domain must be provided"
                ));
            }
            
            // tenantId variable is used below
            String tenantId = tenant.getTenantId();
            
            // Check if tenant is active
            if (tenant.getStatus() != Tenant.TenantStatus.ACTIVE) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                        "error", "Tenant is not active. Please contact administrator."
                ));
            }
            
            // Determine default role if not provided
            Role defaultRole = request.role() != null ? request.role() : Role.VIEWER;
            
            // Create user with PENDING_APPROVAL status
            User user = authService.createUser(
                    tenantId,
                    request.email(),
                    request.firstName(),
                    request.lastName(),
                    request.password(),
                    defaultRole,
                    ApprovalStatus.PENDING_APPROVAL,
                    false // Inactive until approved
            );
            
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "userId", user.getId().toString(),
                    "email", user.getEmail(),
                    "status", "PENDING_APPROVAL",
                    "message", "User account created successfully. Pending admin approval."
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", e.getMessage()
            ));
        } catch (Exception e) {
            logger.error("Failed to create user", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "error", "Failed to create user: " + e.getMessage()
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
                
                // Verify password
                if (!authService.verifyPassword(user, request.password())) {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                            "error", "Invalid email or password. Default admin: admin@togglegopayments.com"
                    ));
                }
                
                Tenant tenant = authService.getTenantById(tenantId);
                
                // Check if user is active
                if (!user.getIsActive()) {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                            "error", "User account is inactive. Please contact administrator."
                    ));
                }
                
                // Check if user is approved
                if (user.getApprovalStatus() != ApprovalStatus.APPROVED) {
                    if (user.getApprovalStatus() == ApprovalStatus.PENDING_APPROVAL) {
                        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                                "error", "User account is pending approval. Please wait for administrator approval."
                        ));
                    } else if (user.getApprovalStatus() == ApprovalStatus.REJECTED) {
                        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                                "error", "User account has been rejected. Please contact administrator."
                        ));
                    }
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
                    
                    // Verify password
                    if (!authService.verifyPassword(user, request.password())) {
                        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                                "error", "Invalid email or password. Default admin: admin@togglegopayments.com"
                        ));
                    }
                    
                    Tenant tenant = authService.getTenantById(tenantId);
                    
                    // Check if user is active
                    if (!user.getIsActive()) {
                        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                                "error", "User account is inactive. Please contact administrator."
                        ));
                    }
                    
                    // Check if user is approved
                    if (user.getApprovalStatus() != ApprovalStatus.APPROVED) {
                        if (user.getApprovalStatus() == ApprovalStatus.PENDING_APPROVAL) {
                            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                                    "error", "User account is pending approval. Please wait for administrator approval."
                            ));
                        } else if (user.getApprovalStatus() == ApprovalStatus.REJECTED) {
                            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                                    "error", "User account has been rejected. Please contact administrator."
                            ));
                        }
                    }
                    
                    // Check if tenant is active
                    if (tenant.getStatus() != Tenant.TenantStatus.ACTIVE) {
                        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                                "error", "Tenant account is not active. Please contact administrator."
                        ));
                    }
                    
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
                        "roles", List.of("ADMIN")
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
    
    @PostMapping("/impersonate")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Impersonate a user (Superadmin only)")
    public ResponseEntity<Map<String, Object>> impersonate(@RequestBody ImpersonateRequest request) {
        try {
            Map<String, Object> result = impersonationService.impersonateUser(
                    request.userId(),
                    request.tenantId()
            );
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", e.getMessage()
            ));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                    "error", e.getMessage()
            ));
        } catch (Exception e) {
            logger.error("Impersonation error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "error", "Failed to impersonate user: " + e.getMessage()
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
    
    public record UserSignupRequest(
            String tenantId,
            String domain,
            String email,
            String firstName,
            String lastName,
            String password,
            Role role
    ) {}
    
    public record ImpersonateRequest(
            String userId,
            String tenantId
    ) {}
    
    public record LoginRequest(String email, String password) {}
}

