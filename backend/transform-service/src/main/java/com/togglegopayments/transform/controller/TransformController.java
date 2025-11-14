package com.togglegopayments.transform.controller;

import com.togglegopayments.transform.service.TransformService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/transform")
public class TransformController {
    
    private final TransformService transformService;
    
    public TransformController(TransformService transformService) {
        this.transformService = transformService;
    }
    
    @PostMapping("/simulate")
    public ResponseEntity<Map<String, Object>> simulate(
            @RequestParam("fileId") String fileId,
            @RequestParam("storagePath") String storagePath,
            @RequestParam("bankId") String bankId,
            @RequestParam(value = "mappingVersion", required = false) Integer mappingVersion) {
        
        TransformService.TransformResult result = transformService.transform(fileId, storagePath, bankId, mappingVersion);
        
        if (result.isSuccess()) {
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "transformedPath", result.getTransformedPath(),
                    "preview", result.getTransformedContent()
            ));
        } else {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", result.getErrorMessage()
            ));
        }
    }
}

