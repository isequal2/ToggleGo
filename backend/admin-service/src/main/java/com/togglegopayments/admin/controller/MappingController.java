package com.togglegopayments.admin.controller;

import com.togglegopayments.admin.service.MappingService;
import com.togglegopayments.common.util.TenantContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    
    public record CreateMappingRequest(String bankId, String mappingDefinition) {}
}

