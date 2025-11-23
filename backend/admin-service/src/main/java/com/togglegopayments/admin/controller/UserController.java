package com.togglegopayments.admin.controller;

import com.togglegopayments.admin.model.Role;
import com.togglegopayments.admin.service.UserService;
import com.togglegopayments.common.util.TenantContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users", description = "User management")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    // @PreAuthorize("hasRole('ADMIN')") // Temporarily disabled for development
    @Operation(summary = "List users with pagination")
    public ResponseEntity<PageResponse<Map<String, Object>>> listUsers(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size,
            @RequestParam(value = "email", required = false) String email) {

        // Check if user is SUPER_ADMIN - if so, allow viewing all tenants
        boolean isSuperAdmin = org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));

        String tenantId;
        try {
            tenantId = TenantContext.getCurrentTenantId();
        } catch (IllegalStateException e) {
            tenantId = "default-tenant";
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        var result = userService.listUsers(tenantId, pageable, email, isSuperAdmin);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    // @PreAuthorize("hasRole('ADMIN')") // Temporarily disabled for development
    @Operation(summary = "Get user details")
    public ResponseEntity<Map<String, Object>> getUser(@PathVariable UUID id) {
        String tenantId = TenantContext.getCurrentTenantId();
        var user = userService.getUser(tenantId, id);
        if (user.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        var u = user.get();
        Map<String, Object> response = new HashMap<>();
        response.put("id", u.getId().toString());
        response.put("email", u.getEmail());
        response.put("firstName", u.getFirstName());
        response.put("lastName", u.getLastName());
        response.put("isActive", u.getIsActive());
        response.put("roles", u.getRoles().stream().map(Enum::name).collect(Collectors.toList()));
        response.put("createdAt", u.getCreatedAt().toString());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    // @PreAuthorize("hasRole('ADMIN')") // Temporarily disabled for development
    @Operation(summary = "Create user")
    public ResponseEntity<Map<String, Object>> createUser(@RequestBody CreateUserRequest request) {
        String tenantId = TenantContext.getCurrentTenantId();
        try {
            var user = userService.createUser(
                    tenantId,
                    request.email(),
                    request.firstName(),
                    request.lastName(),
                    request.password(),
                    request.roles());
            Map<String, Object> response = new HashMap<>();
            response.put("id", user.getId().toString());
            response.put("email", user.getEmail());
            response.put("message", "User created successfully");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/{id}")
    // @PreAuthorize("hasRole('ADMIN')") // Temporarily disabled for development
    @Operation(summary = "Update user")
    public ResponseEntity<Map<String, Object>> updateUser(
            @PathVariable UUID id,
            @RequestBody UpdateUserRequest request) {
        String tenantId = TenantContext.getCurrentTenantId();
        try {
            var user = userService.updateUser(tenantId, id, request.firstName(), request.lastName(),
                    request.isActive());
            Map<String, Object> response = new HashMap<>();
            response.put("id", user.getId().toString());
            response.put("email", user.getEmail());
            response.put("message", "User updated successfully");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/{id}/roles")
    // @PreAuthorize("hasRole('ADMIN')") // Temporarily disabled for development
    @Operation(summary = "Assign roles to user")
    public ResponseEntity<Map<String, Object>> assignRoles(
            @PathVariable UUID id,
            @RequestBody AssignRolesRequest request) {
        String tenantId = TenantContext.getCurrentTenantId();
        try {
            userService.assignRoles(tenantId, id, request.roles());
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Roles assigned successfully");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/{id}/reset-password")
    // @PreAuthorize("hasRole('ADMIN')") // Temporarily disabled for development
    @Operation(summary = "Reset user password")
    public ResponseEntity<Map<String, Object>> resetPassword(
            @PathVariable UUID id,
            @RequestBody ResetPasswordRequest request) {
        String tenantId = TenantContext.getCurrentTenantId();
        try {
            userService.resetPassword(tenantId, id, request.newPassword());
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Password reset successfully");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/pending-approval")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "List users pending approval")
    public ResponseEntity<PageResponse<Map<String, Object>>> getPendingApprovalUsers(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        logger.info("getPendingApprovalUsers called with page={}, size={}", page, size);
        try {
            // Check if user is SUPER_ADMIN - if so, allow viewing all tenants
            var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            logger.info("Authentication: {}", auth != null ? auth.getName() : "null");
            if (auth != null) {
                logger.info("Authorities: {}", auth.getAuthorities());
            }

            boolean isSuperAdmin = auth != null && auth.getAuthorities()
                    .stream()
                    .anyMatch(
                            a -> a.getAuthority().equals("ROLE_SUPER_ADMIN") || a.getAuthority().equals("SUPER_ADMIN"));
            logger.info("Is SUPER_ADMIN: {}", isSuperAdmin);

            String tenantId;
            try {
                tenantId = TenantContext.getCurrentTenantId();
                logger.info("Tenant ID from context: {}", tenantId);
            } catch (IllegalStateException e) {
                // If no tenant in context, use default-tenant (for development)
                tenantId = "default-tenant";
                logger.info("No tenant in context, using default: {}", tenantId);
            }

            Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
            var result = userService.getPendingApprovalUsers(tenantId, pageable, isSuperAdmin);
            logger.info("Returning {} pending users (total: {})", result.content().size(), result.totalElements());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("Error fetching pending approval users", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new PageResponse<>(List.of(), page, size, 0, 0));
        }
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "Approve user")
    public ResponseEntity<Map<String, Object>> approveUser(
            @PathVariable UUID id,
            @RequestBody(required = false) ApproveUserRequest request) {
        try {
            boolean isSuperAdmin = org.springframework.security.core.context.SecurityContextHolder.getContext()
                    .getAuthentication()
                    .getAuthorities()
                    .stream()
                    .anyMatch(
                            a -> a.getAuthority().equals("ROLE_SUPER_ADMIN") || a.getAuthority().equals("SUPER_ADMIN"));

            // Super admins can approve users from any tenant, so we pass null for tenantId
            // Regular admins can only approve users from their own tenant
            String tenantId = isSuperAdmin ? null : TenantContext.getCurrentTenantId();

            Set<Role> roles = request != null ? request.roles() : null;
            userService.approveUser(tenantId, id, roles, isSuperAdmin);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "User approved successfully");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "Reject user")
    public ResponseEntity<Map<String, Object>> rejectUser(@PathVariable UUID id) {
        try {
            boolean isSuperAdmin = org.springframework.security.core.context.SecurityContextHolder.getContext()
                    .getAuthentication()
                    .getAuthorities()
                    .stream()
                    .anyMatch(
                            a -> a.getAuthority().equals("ROLE_SUPER_ADMIN") || a.getAuthority().equals("SUPER_ADMIN"));

            // Super admins can reject users from any tenant, so we pass null for tenantId
            // Regular admins can only reject users from their own tenant
            String tenantId = isSuperAdmin ? null : TenantContext.getCurrentTenantId();

            userService.rejectUser(tenantId, id, isSuperAdmin);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "User rejected successfully");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    public record CreateUserRequest(String email, String firstName, String lastName, String password, Set<Role> roles) {
    }

    public record UpdateUserRequest(String firstName, String lastName, Boolean isActive) {
    }

    public record AssignRolesRequest(Set<Role> roles) {
    }

    public record ResetPasswordRequest(String newPassword) {
    }

    public record ApproveUserRequest(Set<Role> roles) {
    }

    public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {
    }
}
