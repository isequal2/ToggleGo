package com.togglegopayments.admin.service;

import com.togglegopayments.admin.model.Permission;
import com.togglegopayments.admin.model.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class PermissionService {

    // Role to Permissions mapping
    private static final Map<Role, Set<Permission>> ROLE_PERMISSIONS = new HashMap<>();

    static {
        // SUPER_ADMIN has all permissions
        ROLE_PERMISSIONS.put(Role.SUPER_ADMIN, EnumSet.allOf(Permission.class));

        // ADMIN (tenant-scoped) has most permissions except tenant management
        Set<Permission> adminPerms = EnumSet.of(
                Permission.FILES_VIEW, Permission.FILES_UPLOAD, Permission.FILES_DELETE,
                Permission.MAPPINGS_VIEW, Permission.MAPPINGS_CREATE, Permission.MAPPINGS_EDIT,
                Permission.MAPPINGS_DELETE,
                Permission.TRANSFORMATIONS_VIEW, Permission.TRANSFORMATIONS_SIMULATE, Permission.TRANSFORMATIONS_RETRY,
                Permission.BANKS_VIEW, Permission.BANKS_MANAGE,
                Permission.USERS_VIEW, Permission.USERS_MANAGE,
                Permission.BILLING_VIEW, Permission.BILLING_MANAGE,
                Permission.AUDIT_VIEW);
        ROLE_PERMISSIONS.put(Role.ADMIN, adminPerms);

        // OPERATOR has limited permissions
        Set<Permission> operatorPerms = EnumSet.of(
                Permission.FILES_VIEW,
                Permission.TRANSFORMATIONS_VIEW,
                Permission.BANKS_VIEW);
        ROLE_PERMISSIONS.put(Role.OPERATOR, operatorPerms);

        // VIEWER has read-only permissions
        Set<Permission> viewerPerms = EnumSet.of(
                Permission.FILES_VIEW,
                Permission.MAPPINGS_VIEW,
                Permission.TRANSFORMATIONS_VIEW,
                Permission.BANKS_VIEW,
                Permission.BILLING_VIEW);
        ROLE_PERMISSIONS.put(Role.VIEWER, viewerPerms);

        // BILLING_MANAGER has billing and view permissions
        Set<Permission> billingPerms = EnumSet.of(
                Permission.FILES_VIEW,
                Permission.MAPPINGS_VIEW,
                Permission.TRANSFORMATIONS_VIEW,
                Permission.BILLING_VIEW, Permission.BILLING_MANAGE);
        ROLE_PERMISSIONS.put(Role.BILLING_MANAGER, billingPerms);
    }

    public Set<Permission> getPermissionsForRole(Role role) {
        return ROLE_PERMISSIONS.getOrDefault(role, Collections.emptySet());
    }

    public boolean hasPermission(Role role, Permission permission) {
        Set<Permission> permissions = getPermissionsForRole(role);
        return permissions.contains(permission);
    }

    public boolean currentUserHasPermission(Permission permission) {
        try {
            var authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null) {
                return false;
            }

            // Extract roles from authorities
            Set<Role> userRoles = new HashSet<>();
            for (GrantedAuthority authority : authentication.getAuthorities()) {
                try {
                    String authorityName = authority.getAuthority();
                    if (authorityName.startsWith("ROLE_")) {
                        authorityName = authorityName.substring(5);
                    }
                    Role role = Role.valueOf(authorityName);
                    userRoles.add(role);
                } catch (IllegalArgumentException e) {
                    // Not a role, skip
                }
            }

            // Check if any role has the permission
            for (Role role : userRoles) {
                if (hasPermission(role, permission)) {
                    return true;
                }
            }

            return false;
        } catch (Exception e) {
            return false;
        }
    }

    public Set<Permission> getCurrentUserPermissions() {
        Set<Permission> allPermissions = new HashSet<>();
        try {
            var authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null) {
                return allPermissions;
            }

            for (GrantedAuthority authority : authentication.getAuthorities()) {
                try {
                    String authorityName = authority.getAuthority();
                    // System.out.println("Processing authority: " + authorityName); // Debug log
                    if (authorityName.startsWith("ROLE_")) {
                        authorityName = authorityName.substring(5);
                    }
                    Role role = Role.valueOf(authorityName);
                    Set<Permission> rolePermissions = getPermissionsForRole(role);
                    // System.out.println("Role: " + role + ", Permissions: " +
                    // rolePermissions.size()); // Debug log
                    allPermissions.addAll(rolePermissions);
                } catch (IllegalArgumentException e) {
                    // System.out.println("Failed to map authority to role: " +
                    // authority.getAuthority()); // Debug log
                    // Not a role, skip
                }
            }
        } catch (Exception e) {
            // Return empty set on error
            e.printStackTrace();
        }
        return allPermissions;
    }
}
