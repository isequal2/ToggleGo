package com.togglegopayments.admin.model;

public enum Permission {
    // File permissions
    FILES_VIEW,
    FILES_UPLOAD,
    FILES_DELETE,
    
    // Mapping permissions
    MAPPINGS_VIEW,
    MAPPINGS_CREATE,
    MAPPINGS_EDIT,
    MAPPINGS_DELETE,
    
    // Transformation permissions
    TRANSFORMATIONS_VIEW,
    TRANSFORMATIONS_SIMULATE,
    TRANSFORMATIONS_RETRY,
    
    // Bank permissions
    BANKS_VIEW,
    BANKS_MANAGE,
    
    // Tenant permissions (Super Admin only)
    TENANTS_VIEW,
    TENANTS_MANAGE,
    
    // User permissions
    USERS_VIEW,
    USERS_MANAGE,
    
    // Billing permissions
    BILLING_VIEW,
    BILLING_MANAGE,
    
    // Audit permissions
    AUDIT_VIEW
}

