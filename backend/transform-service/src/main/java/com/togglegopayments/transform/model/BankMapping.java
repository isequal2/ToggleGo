package com.togglegopayments.transform.model;

import com.togglegopayments.common.model.TenantAware;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "bank_mappings")
public class BankMapping extends TenantAware {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "bank_id", nullable = false)
    private String bankId;
    
    @Column(name = "version", nullable = false)
    private Integer version;
    
    @Column(name = "mapping_definition", columnDefinition = "TEXT")
    private String mappingDefinition; // JSON string
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getBankId() {
        return bankId;
    }
    
    public void setBankId(String bankId) {
        this.bankId = bankId;
    }
    
    public Integer getVersion() {
        return version;
    }
    
    public void setVersion(Integer version) {
        this.version = version;
    }
    
    public String getMappingDefinition() {
        return mappingDefinition;
    }
    
    public void setMappingDefinition(String mappingDefinition) {
        this.mappingDefinition = mappingDefinition;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
}

