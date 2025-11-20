package com.togglegopayments.admin.controller;

import com.togglegopayments.admin.service.MappingService;
import com.togglegopayments.common.util.TenantContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/mappings")
@Tag(name = "Bank Mappings", description = "Manage bank-specific payment mappings")
public class MappingController {
    
    private final MappingService mappingService;
    
    public MappingController(MappingService mappingService) {
        this.mappingService = mappingService;
    }
    
    @PostMapping
    @Operation(summary = "Create a new bank mapping")
    public ResponseEntity<Map<String, Object>> createMapping(@RequestBody CreateMappingRequest request) {
        String tenantId = TenantContext.getCurrentTenantId();
        var mapping = mappingService.createMapping(tenantId, request.bankId(), request.mappingDefinition());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id", mapping.getId().toString(),
                "bankId", mapping.getBankId(),
                "version", mapping.getVersion()
        ));
    }
    
    @GetMapping
    @Operation(summary = "List all mappings with pagination")
    public ResponseEntity<PageResponse<Map<String, Object>>> listMappings(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size,
            @RequestParam(value = "bankId", required = false) String bankId,
            @RequestParam(value = "isActive", required = false) Boolean isActive) {
        String tenantId = TenantContext.getCurrentTenantId();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        var result = mappingService.listMappings(tenantId, pageable, bankId, isActive);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/{bankId}")
    @Operation(summary = "Get mappings for a bank")
    public ResponseEntity<List<Map<String, Object>>> getMappings(@PathVariable String bankId) {
        String tenantId = TenantContext.getCurrentTenantId();
        var mappings = mappingService.getMappings(tenantId, bankId);
        return ResponseEntity.ok(mappings);
    }
    
    @GetMapping("/{bankId}/versions/{version}")
    @Operation(summary = "Get a specific mapping version")
    public ResponseEntity<Map<String, Object>> getMappingVersion(
            @PathVariable String bankId,
            @PathVariable Integer version) {
        String tenantId = TenantContext.getCurrentTenantId();
        var mapping = mappingService.getMapping(tenantId, bankId, version);
        return ResponseEntity.ok(mapping);
    }
    
    @PutMapping("/{bankId}/versions/{version}/activate")
    @Operation(summary = "Activate a mapping version")
    public ResponseEntity<Map<String, Object>> activateMapping(
            @PathVariable String bankId,
            @PathVariable Integer version) {
        String tenantId = TenantContext.getCurrentTenantId();
        mappingService.activateMapping(tenantId, bankId, version);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Mapping activated successfully");
        response.put("bankId", bankId);
        response.put("version", version);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{bankId}/versions/{version}/deactivate")
    @Operation(summary = "Deactivate a mapping version")
    public ResponseEntity<Map<String, Object>> deactivateMapping(
            @PathVariable String bankId,
            @PathVariable Integer version) {
        String tenantId = TenantContext.getCurrentTenantId();
        mappingService.deactivateMapping(tenantId, bankId, version);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Mapping deactivated successfully");
        response.put("bankId", bankId);
        response.put("version", version);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{bankId}/versions/{version}")
    @Operation(summary = "Delete a mapping version")
    public ResponseEntity<Void> deleteMapping(
            @PathVariable String bankId,
            @PathVariable Integer version) {
        String tenantId = TenantContext.getCurrentTenantId();
        mappingService.deleteMapping(tenantId, bankId, version);
        return ResponseEntity.noContent().build();
    }
    
    @PutMapping("/{bankId}/update")
    @Operation(summary = "Update a mapping (creates a new version)")
    public ResponseEntity<Map<String, Object>> updateMapping(
            @PathVariable("bankId") String bankId,
            @RequestBody UpdateMappingRequest request) {
        String tenantId = TenantContext.getCurrentTenantId();
        var mapping = mappingService.updateMapping(tenantId, bankId, request.mappingDefinition());
        return ResponseEntity.ok(Map.of(
                "id", mapping.getId().toString(),
                "bankId", mapping.getBankId(),
                "version", mapping.getVersion(),
                "message", "Mapping updated successfully. New version created."
        ));
    }
    
    public record CreateMappingRequest(String bankId, String mappingDefinition) {}
    public record UpdateMappingRequest(String mappingDefinition) {}
    public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {}
}

