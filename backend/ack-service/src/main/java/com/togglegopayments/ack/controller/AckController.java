package com.togglegopayments.ack.controller;

import com.togglegopayments.ack.model.AcknowledgmentFile;
import com.togglegopayments.ack.service.AckService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/ack")
public class AckController {
    
    private final AckService ackService;
    
    public AckController(AckService ackService) {
        this.ackService = ackService;
    }
    
    @PostMapping(value = "/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AckResponse> uploadAcknowledgment(@RequestParam("file") MultipartFile file) {
        try {
            AcknowledgmentFile ackFile = ackService.processAcknowledgment(
                    file.getOriginalFilename(),
                    file.getInputStream(),
                    file.getContentType(),
                    file.getSize()
            );
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new AckResponse(ackFile.getId().toString(), ackFile.getFileName(), ackFile.getStatus().name()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new AckResponse(null, file.getOriginalFilename(), "ERROR"));
        }
    }
    
    public record AckResponse(String ackFileId, String fileName, String status) {}
}

