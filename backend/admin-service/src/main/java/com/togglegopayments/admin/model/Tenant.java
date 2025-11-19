package com.togglegopayments.admin.model;

import com.togglegopayments.common.model.TenantAware;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "tenants", indexes = {
    @Index(name = "idx_tenant_status", columnList = "status"),
    @Index(name = "idx_tenant_name", columnList = "name")
})
public class Tenant extends TenantAware {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "name", nullable = false)
    private String name;
    
    @Column(name = "domain")
    private String domain;
    
    @Column(name = "contact_email", nullable = false)
    private String contactEmail;
    
    @Column(name = "contact_phone")
    private String contactPhone;
    
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private TenantStatus status = TenantStatus.PENDING_APPROVAL;
    
    @Column(name = "keycloak_realm_id")
    private String keycloakRealmId;
    
    @Column(name = "subscription_plan")
    @Enumerated(EnumType.STRING)
    private BillingPlan subscriptionPlan = BillingPlan.FREE;
    
    @Column(name = "payment_method_id")
    private String paymentMethodId;
    
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDomain() {
        return domain;
    }
    
    public void setDomain(String domain) {
        this.domain = domain;
    }
    
    public String getContactEmail() {
        return contactEmail;
    }
    
    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }
    
    public String getContactPhone() {
        return contactPhone;
    }
    
    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }
    
    public TenantStatus getStatus() {
        return status;
    }
    
    public void setStatus(TenantStatus status) {
        this.status = status;
    }
    
    public String getKeycloakRealmId() {
        return keycloakRealmId;
    }
    
    public void setKeycloakRealmId(String keycloakRealmId) {
        this.keycloakRealmId = keycloakRealmId;
    }
    
    public BillingPlan getSubscriptionPlan() {
        return subscriptionPlan;
    }
    
    public void setSubscriptionPlan(BillingPlan subscriptionPlan) {
        this.subscriptionPlan = subscriptionPlan;
    }
    
    public String getPaymentMethodId() {
        return paymentMethodId;
    }
    
    public void setPaymentMethodId(String paymentMethodId) {
        this.paymentMethodId = paymentMethodId;
    }
    
    public enum TenantStatus {
        PENDING_APPROVAL,
        ACTIVE,
        SUSPENDED,
        INACTIVE
    }
    
    public enum BillingPlan {
        FREE,
        BASIC,
        PROFESSIONAL,
        ENTERPRISE
    }
}

