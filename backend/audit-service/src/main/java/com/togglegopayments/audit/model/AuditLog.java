package com.togglegopayments.audit.model;

import com.togglegopayments.common.model.TenantAware;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "audit_logs", indexes = {
    @Index(name = "idx_tenant_action", columnList = "tenant_id,action_type"),
    @Index(name = "idx_tenant_timestamp", columnList = "tenant_id,timestamp")
})
public class AuditLog extends TenantAware {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "action_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private ActionType actionType;
    
    @Column(name = "entity_type")
    private String entityType;
    
    @Column(name = "entity_id")
    private String entityId;
    
    @Column(name = "user_id")
    private String userId;
    
    @Column(name = "action_details", columnDefinition = "TEXT")
    private String actionDetails;
    
    @Column(name = "timestamp", nullable = false, updatable = false)
    private java.time.Instant timestamp;
    
    @Column(name = "ip_address")
    private String ipAddress;
    
    @Column(name = "result")
    @Enumerated(EnumType.STRING)
    private Result result = Result.SUCCESS;
    
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public ActionType getActionType() {
        return actionType;
    }
    
    public void setActionType(ActionType actionType) {
        this.actionType = actionType;
    }
    
    public String getEntityType() {
        return entityType;
    }
    
    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }
    
    public String getEntityId() {
        return entityId;
    }
    
    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getActionDetails() {
        return actionDetails;
    }
    
    public void setActionDetails(String actionDetails) {
        this.actionDetails = actionDetails;
    }
    
    public java.time.Instant getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(java.time.Instant timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getIpAddress() {
        return ipAddress;
    }
    
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
    
    public Result getResult() {
        return result;
    }
    
    public void setResult(Result result) {
        this.result = result;
    }
    
    public enum ActionType {
        MAPPING_CREATED, MAPPING_UPDATED, MAPPING_DELETED,
        FILE_INGESTED, FILE_VALIDATED, FILE_TRANSFORMED, FILE_DISPATCHED,
        PAYMENT_RECONCILED, EXCEPTION_CREATED,
        USER_LOGIN, USER_LOGOUT, PERMISSION_CHANGED
    }
    
    public enum Result {
        SUCCESS, FAILURE, PARTIAL
    }
}

