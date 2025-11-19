package com.togglegopayments.transform.controller;

import com.togglegopayments.common.util.TenantContext;
import com.togglegopayments.transform.model.TransformationRecord;
import com.togglegopayments.transform.repository.TransformationRecordRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transform/conversions")
@Tag(name = "Conversions", description = "Transformation history and management")
public class ConversionController {
    
    private final TransformationRecordRepository repository;
    
    public ConversionController(TransformationRecordRepository repository) {
        this.repository = repository;
    }
    
    @GetMapping
    @Operation(summary = "List transformations with pagination")
    public ResponseEntity<PageResponse<Map<String, Object>>> listConversions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String bankId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String fileId) {
        String tenantId = TenantContext.getCurrentTenantId();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        
        Specification<TransformationRecord> spec = Specification.where((root, query, cb) -> 
            cb.equal(root.get("tenantId"), tenantId));
        
        if (bankId != null && !bankId.isEmpty()) {
            spec = spec.and((root, query, cb) -> 
                cb.equal(root.get("bankId"), bankId));
        }
        
        if (status != null && !status.isEmpty()) {
            spec = spec.and((root, query, cb) -> 
                cb.equal(root.get("status"), TransformationRecord.TransformationStatus.valueOf(status)));
        }
        
        if (fileId != null && !fileId.isEmpty()) {
            spec = spec.and((root, query, cb) -> 
                cb.equal(root.get("sourceFileId"), fileId));
        }
        
        Page<TransformationRecord> records = repository.findAll(spec, pageable);
        
        Page<Map<String, Object>> result = records.map(record -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", record.getId().toString());
            map.put("sourceFileId", record.getSourceFileId());
            map.put("bankId", record.getBankId());
            map.put("status", record.getStatus().name());
            map.put("mappingVersion", record.getMappingVersion());
            map.put("errorMessage", record.getErrorMessage());
            map.put("createdAt", record.getCreatedAt().toString());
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
    
    @GetMapping("/{id}")
    @Operation(summary = "Get transformation details")
    public ResponseEntity<Map<String, Object>> getConversion(@PathVariable UUID id) {
        String tenantId = TenantContext.getCurrentTenantId();
        var record = repository.findById(id)
                .filter(r -> r.getTenantId().equals(tenantId))
                .orElse(null);
        
        if (record == null) {
            return ResponseEntity.notFound().build();
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("id", record.getId().toString());
        response.put("sourceFileId", record.getSourceFileId());
        response.put("sourceStoragePath", record.getSourceStoragePath());
        response.put("transformedStoragePath", record.getTransformedStoragePath());
        response.put("bankId", record.getBankId());
        response.put("mappingVersion", record.getMappingVersion());
        response.put("status", record.getStatus().name());
        response.put("errorMessage", record.getErrorMessage());
        response.put("createdAt", record.getCreatedAt().toString());
        
        return ResponseEntity.ok(response);
    }
    
    public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {}
}

