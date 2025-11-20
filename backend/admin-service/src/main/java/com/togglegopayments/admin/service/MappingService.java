package com.togglegopayments.admin.service;

import com.togglegopayments.transform.model.BankMapping;
import com.togglegopayments.transform.repository.BankMappingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class MappingService {
    
    @Autowired
    private BankMappingRepository mappingRepository;
    
    @Transactional
    public BankMapping createMapping(String tenantId, String bankId, String mappingDefinition) {
        // Get latest version
        var latest = mappingRepository.findFirstByTenantIdAndBankIdAndIsActiveTrueOrderByVersionDesc(tenantId, bankId);
        int nextVersion = latest.map(m -> m.getVersion() + 1).orElse(1);
        
        BankMapping mapping = new BankMapping();
        mapping.setTenantId(tenantId);
        mapping.setBankId(bankId);
        mapping.setVersion(nextVersion);
        mapping.setMappingDefinition(mappingDefinition);
        mapping.setIsActive(true);
        
        return mappingRepository.save(mapping);
    }
    
    public List<Map<String, Object>> getMappings(String tenantId, String bankId) {
        return mappingRepository.findAll().stream()
                .filter(m -> m.getTenantId().equals(tenantId) && m.getBankId().equals(bankId))
                .map(m -> {
                    Map<String, Object> map = new java.util.HashMap<>();
                    map.put("id", m.getId().toString());
                    map.put("bankId", m.getBankId());
                    map.put("version", m.getVersion());
                    map.put("isActive", m.getIsActive());
                    return map;
                })
                .collect(Collectors.toList());
    }
    
    public Map<String, Object> getMapping(String tenantId, String bankId, Integer version) {
        var mapping = mappingRepository.findByTenantIdAndBankIdAndVersion(tenantId, bankId, version)
                .orElseThrow(() -> new IllegalArgumentException("Mapping not found"));
        
        Map<String, Object> map = new HashMap<>();
        map.put("id", mapping.getId().toString());
        map.put("bankId", mapping.getBankId());
        map.put("version", mapping.getVersion());
        map.put("mappingDefinition", mapping.getMappingDefinition());
        map.put("isActive", mapping.getIsActive());
        map.put("createdAt", mapping.getCreatedAt().toString());
        return map;
    }
    
    public com.togglegopayments.admin.controller.MappingController.PageResponse<Map<String, Object>> listMappings(
            String tenantId, Pageable pageable, String bankId, Boolean isActive) {
        Specification<BankMapping> spec = Specification.where((root, query, cb) -> 
            cb.equal(root.get("tenantId"), tenantId));
        
        if (bankId != null && !bankId.isEmpty()) {
            spec = spec.and((root, query, cb) -> 
                cb.equal(root.get("bankId"), bankId));
        }
        
        if (isActive != null) {
            spec = spec.and((root, query, cb) -> 
                cb.equal(root.get("isActive"), isActive));
        }
        
        Page<BankMapping> mappings = mappingRepository.findAll(spec, pageable);
        
        Page<Map<String, Object>> result = mappings.map(m -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", m.getId().toString());
            map.put("bankId", m.getBankId());
            map.put("version", m.getVersion());
            map.put("isActive", m.getIsActive());
            map.put("createdAt", m.getCreatedAt().toString());
            return map;
        });
        
        return new com.togglegopayments.admin.controller.MappingController.PageResponse<>(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }
    
    @Transactional
    public void activateMapping(String tenantId, String bankId, Integer version) {
        // Deactivate all other versions for this bank
        var allMappings = mappingRepository.findAll().stream()
                .filter(m -> m.getTenantId().equals(tenantId) && m.getBankId().equals(bankId))
                .collect(Collectors.toList());
        
        for (BankMapping m : allMappings) {
            m.setIsActive(false);
        }
        
        // Activate the specified version
        var mapping = mappingRepository.findByTenantIdAndBankIdAndVersion(tenantId, bankId, version)
                .orElseThrow(() -> new IllegalArgumentException("Mapping not found"));
        mapping.setIsActive(true);
        mappingRepository.saveAll(allMappings);
    }
    
    @Transactional
    public void deactivateMapping(String tenantId, String bankId, Integer version) {
        var mapping = mappingRepository.findByTenantIdAndBankIdAndVersion(tenantId, bankId, version)
                .orElseThrow(() -> new IllegalArgumentException("Mapping not found"));
        mapping.setIsActive(false);
        mappingRepository.save(mapping);
    }
    
    @Transactional
    public void deleteMapping(String tenantId, String bankId, Integer version) {
        var mapping = mappingRepository.findByTenantIdAndBankIdAndVersion(tenantId, bankId, version)
                .orElseThrow(() -> new IllegalArgumentException("Mapping not found"));
        mappingRepository.delete(mapping);
    }
    
    @Transactional
    public BankMapping updateMapping(String tenantId, String bankId, String mappingDefinition) {
        // Get latest version to determine next version number
        var latest = mappingRepository.findAll().stream()
                .filter(m -> m.getTenantId().equals(tenantId) && m.getBankId().equals(bankId))
                .max((m1, m2) -> Integer.compare(m1.getVersion(), m2.getVersion()));
        
        int nextVersion = latest.map(m -> m.getVersion() + 1).orElse(1);
        
        // Create new version
        BankMapping mapping = new BankMapping();
        mapping.setTenantId(tenantId);
        mapping.setBankId(bankId);
        mapping.setVersion(nextVersion);
        mapping.setMappingDefinition(mappingDefinition);
        mapping.setIsActive(true); // New version is active by default
        
        // Deactivate all previous versions for this bank
        var allMappings = mappingRepository.findAll().stream()
                .filter(m -> m.getTenantId().equals(tenantId) && m.getBankId().equals(bankId))
                .collect(Collectors.toList());
        
        for (BankMapping m : allMappings) {
            m.setIsActive(false);
        }
        mappingRepository.saveAll(allMappings);
        
        return mappingRepository.save(mapping);
    }
}

