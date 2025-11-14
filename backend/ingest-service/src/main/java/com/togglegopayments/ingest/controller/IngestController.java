package com.togglegopayments.ingest.controller;

import com.togglegopayments.ingest.model.IngestedFile;
import com.togglegopayments.ingest.service.IngestService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ingest")
public class IngestController {
    
    private final IngestService ingestService;
    
    public IngestController(IngestService ingestService) {
        this.ingestService = ingestService;
    }
    
    @PostMapping(value = "/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<IngestResponse> ingestFile(@RequestParam("file") MultipartFile file) {
        try {
            IngestedFile ingested = ingestService.ingestFile(
                    file.getOriginalFilename(),
                    file.getInputStream(),
                    file.getContentType(),
                    file.getSize()
            );
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new IngestResponse(ingested.getId().toString(), ingested.getFileName(), ingested.getStatus().name()));
        } catch (IllegalArgumentException e) {
            // Duplicate file detected - extract file ID from exception message if available
            String existingFileId = null;
            if (e.getMessage() != null && e.getMessage().contains(": ")) {
                try {
                    existingFileId = e.getMessage().substring(e.getMessage().lastIndexOf(": ") + 2);
                } catch (Exception ex) {
                    // Ignore parsing errors
                }
            }
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new IngestResponse(existingFileId, file.getOriginalFilename(), "DUPLICATE"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new IngestResponse(null, file.getOriginalFilename(), "ERROR"));
        }
    }
    
    @GetMapping("/files")
    public ResponseEntity<List<FileInfoResponse>> listFiles() {
        try {
            var files = ingestService.listFiles();
            var response = files.stream()
                    .map(f -> new FileInfoResponse(
                            f.getId().toString(),
                            f.getFileName(),
                            f.getStoragePath(),
                            f.getStatus().name(),
                            f.getFileSize()
                    ))
                    .toList();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    public record IngestResponse(String fileId, String fileName, String status) {}
    public record FileInfoResponse(String fileId, String fileName, String storagePath, String status, Long fileSize) {}
}

