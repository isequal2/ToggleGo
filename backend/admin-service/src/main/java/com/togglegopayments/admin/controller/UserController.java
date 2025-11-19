package com.togglegopayments.admin.controller;

import com.togglegopayments.admin.model.Role;
import com.togglegopayments.admin.model.User;
import com.togglegopayments.admin.service.UserService;
import com.togglegopayments.common.util.TenantContext;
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
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users", description = "User management")
public class UserController {
    
    private final UserService userService;
    
    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    @GetMapping
    // @PreAuthorize("hasRole('TENANT_ADMIN') or hasRole('ADMIN')") // Temporarily disabled for development
    @Operation(summary = "List users with pagination")
    public ResponseEntity<PageResponse<Map<String, Object>>> listUsers(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size,
            @RequestParam(value = "email", required = false) String email) {
        String tenantId = TenantContext.getCurrentTenantId();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        var result = userService.listUsers(tenantId, pageable, email);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/{id}")
    // @PreAuthorize("hasRole('TENANT_ADMIN') or hasRole('ADMIN')") // Temporarily disabled for development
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
    // @PreAuthorize("hasRole('TENANT_ADMIN')") // Temporarily disabled for development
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
                    request.roles()
            );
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
    // @PreAuthorize("hasRole('TENANT_ADMIN')") // Temporarily disabled for development
    @Operation(summary = "Update user")
    public ResponseEntity<Map<String, Object>> updateUser(
            @PathVariable UUID id,
            @RequestBody UpdateUserRequest request) {
        String tenantId = TenantContext.getCurrentTenantId();
        try {
            var user = userService.updateUser(tenantId, id, request.firstName(), request.lastName(), request.isActive());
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
    // @PreAuthorize("hasRole('TENANT_ADMIN')") // Temporarily disabled for development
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
    // @PreAuthorize("hasRole('TENANT_ADMIN')") // Temporarily disabled for development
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
    
    public record CreateUserRequest(String email, String firstName, String lastName, String password, Set<Role> roles) {}
    public record UpdateUserRequest(String firstName, String lastName, Boolean isActive) {}
    public record AssignRolesRequest(Set<Role> roles) {}
    public record ResetPasswordRequest(String newPassword) {}
    public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {}
}

