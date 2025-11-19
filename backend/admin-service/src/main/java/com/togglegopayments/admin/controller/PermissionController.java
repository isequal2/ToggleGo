package com.togglegopayments.admin.controller;

import com.togglegopayments.admin.model.Permission;
import com.togglegopayments.admin.service.PermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/permissions")
@Tag(name = "Permissions", description = "Permission management")
public class PermissionController {
    
    private final PermissionService permissionService;
    
    public PermissionController(PermissionService permissionService) {
        this.permissionService = permissionService;
    }
    
    @GetMapping("/current")
    @Operation(summary = "Get current user permissions")
    public ResponseEntity<Set<String>> getCurrentUserPermissions() {
        Set<Permission> permissions = permissionService.getCurrentUserPermissions();
        Set<String> permissionNames = permissions.stream()
                .map(Enum::name)
                .collect(Collectors.toSet());
        return ResponseEntity.ok(permissionNames);
    }
}

