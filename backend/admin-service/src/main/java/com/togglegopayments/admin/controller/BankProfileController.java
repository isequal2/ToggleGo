package com.togglegopayments.admin.controller;

import com.togglegopayments.admin.model.BankProfile;
import com.togglegopayments.admin.repository.BankProfileRepository;
import com.togglegopayments.common.util.TenantContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/banks")
@Tag(name = "Bank Profiles", description = "Bank profile management")
public class BankProfileController {
    
    private final BankProfileRepository repository;
    
    public BankProfileController(BankProfileRepository repository) {
        this.repository = repository;
    }
    
    @GetMapping
    @Operation(summary = "List bank profiles with pagination")
    public ResponseEntity<PageResponse<Map<String, Object>>> listBanks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String bankId,
            @RequestParam(required = false) Boolean isActive) {
        String tenantId = TenantContext.getCurrentTenantId();
        Pageable pageable = PageRequest.of(page, size, Sort.by("bankName").ascending());
        
        Specification<BankProfile> spec = Specification.where((root, query, cb) -> 
            cb.equal(root.get("tenantId"), tenantId));
        
        if (bankId != null && !bankId.isEmpty()) {
            spec = spec.and((root, query, cb) -> 
                cb.equal(root.get("bankId"), bankId));
        }
        
        if (isActive != null) {
            spec = spec.and((root, query, cb) -> 
                cb.equal(root.get("isActive"), isActive));
        }
        
        Page<BankProfile> banks = repository.findAll(spec, pageable);
        
        Page<Map<String, Object>> result = banks.map(bank -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", bank.getId().toString());
            map.put("bankId", bank.getBankId());
            map.put("bankName", bank.getBankName());
            map.put("bicCode", bank.getBicCode());
            map.put("countryCode", bank.getCountryCode());
            map.put("isActive", bank.getIsActive());
            return map;
        });
        
        return ResponseEntity.ok(new PageResponse<>(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        ));
    }
    
    @PostMapping
    @Operation(summary = "Create bank profile")
    public ResponseEntity<Map<String, Object>> createBank(@RequestBody CreateBankRequest request) {
        String tenantId = TenantContext.getCurrentTenantId();
        
        if (repository.findByTenantIdAndBankId(tenantId, request.bankId()).isPresent()) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Bank profile already exists");
            return ResponseEntity.badRequest().body(error);
        }
        
        BankProfile bank = new BankProfile();
        bank.setTenantId(tenantId);
        bank.setBankId(request.bankId());
        bank.setBankName(request.bankName());
        bank.setBicCode(request.bicCode());
        bank.setCountryCode(request.countryCode());
        bank.setIsActive(true);
        
        bank = repository.save(bank);
        
        Map<String, Object> response = new HashMap<>();
        response.put("id", bank.getId().toString());
        response.put("bankId", bank.getBankId());
        response.put("message", "Bank profile created successfully");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update bank profile")
    public ResponseEntity<Map<String, Object>> updateBank(
            @PathVariable UUID id,
            @RequestBody UpdateBankRequest request) {
        String tenantId = TenantContext.getCurrentTenantId();
        
        BankProfile bank = repository.findById(id)
                .filter(b -> b.getTenantId().equals(tenantId))
                .orElse(null);
        
        if (bank == null) {
            return ResponseEntity.notFound().build();
        }
        
        if (request.bankName() != null) bank.setBankName(request.bankName());
        if (request.bicCode() != null) bank.setBicCode(request.bicCode());
        if (request.countryCode() != null) bank.setCountryCode(request.countryCode());
        if (request.isActive() != null) bank.setIsActive(request.isActive());
        
        bank = repository.save(bank);
        
        Map<String, Object> response = new HashMap<>();
        response.put("id", bank.getId().toString());
        response.put("message", "Bank profile updated successfully");
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete bank profile")
    public ResponseEntity<Void> deleteBank(@PathVariable UUID id) {
        String tenantId = TenantContext.getCurrentTenantId();
        
        BankProfile bank = repository.findById(id)
                .filter(b -> b.getTenantId().equals(tenantId))
                .orElse(null);
        
        if (bank == null) {
            return ResponseEntity.notFound().build();
        }
        
        repository.delete(bank);
        return ResponseEntity.noContent().build();
    }
    
    public record CreateBankRequest(String bankId, String bankName, String bicCode, String countryCode) {}
    public record UpdateBankRequest(String bankName, String bicCode, String countryCode, Boolean isActive) {}
    public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {}
}

