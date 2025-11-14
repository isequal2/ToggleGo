package com.togglegopayments.admin.model;

import com.togglegopayments.common.model.TenantAware;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "bank_profiles")
public class BankProfile extends TenantAware {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "bank_id", nullable = false, unique = true)
    private String bankId;
    
    @Column(name = "bank_name", nullable = false)
    private String bankName;
    
    @Column(name = "protocol")
    @Enumerated(EnumType.STRING)
    private Protocol protocol = Protocol.SFTP;
    
    @Column(name = "endpoint_url")
    private String endpointUrl;
    
    @Column(name = "credentials", columnDefinition = "TEXT")
    private String credentials; // Encrypted JSON
    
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
    
    public String getBankName() {
        return bankName;
    }
    
    public void setBankName(String bankName) {
        this.bankName = bankName;
    }
    
    public Protocol getProtocol() {
        return protocol;
    }
    
    public void setProtocol(Protocol protocol) {
        this.protocol = protocol;
    }
    
    public String getEndpointUrl() {
        return endpointUrl;
    }
    
    public void setEndpointUrl(String endpointUrl) {
        this.endpointUrl = endpointUrl;
    }
    
    public String getCredentials() {
        return credentials;
    }
    
    public void setCredentials(String credentials) {
        this.credentials = credentials;
    }
    
    public enum Protocol {
        SFTP, HTTPS_MTLS
    }
}

