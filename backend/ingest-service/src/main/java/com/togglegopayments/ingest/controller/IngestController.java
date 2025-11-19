package com.togglegopayments.ingest.controller;

import com.togglegopayments.ingest.model.IngestedFile;
import com.togglegopayments.ingest.service.IngestService;
import com.togglegopayments.ingest.service.StorageService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ingest")
public class IngestController {
    
    private final IngestService ingestService;
    private final StorageService storageService;
    
    public IngestController(IngestService ingestService, StorageService storageService) {
        this.ingestService = ingestService;
        this.storageService = storageService;
    }
    
    @PostMapping(value = "/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<IngestResponse> ingestFile(@RequestParam("file") MultipartFile file) {
        // Check if file processing is allowed (feature gating)
        // This would check billing limits, but for now we allow all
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
    public ResponseEntity<PageResponse<FileInfoResponse>> listFiles(
            @RequestParam(required = false, defaultValue = "0") String page,
            @RequestParam(required = false, defaultValue = "20") String size,
            @RequestParam(required = false, defaultValue = "createdAt") String sortBy,
            @RequestParam(required = false, defaultValue = "DESC") String sortDir,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String fileName) {
        try {
            int pageNum = Integer.parseInt(page != null ? page : "0");
            int sizeNum = Integer.parseInt(size != null ? size : "20");
            Sort sort = (sortDir != null && sortDir.equalsIgnoreCase("ASC")) 
                    ? Sort.by(sortBy != null ? sortBy : "createdAt").ascending() 
                    : Sort.by(sortBy != null ? sortBy : "createdAt").descending();
            Pageable pageable = PageRequest.of(pageNum, sizeNum, sort);
            
            var files = ingestService.listFiles(pageable, status, fileName);
            var response = files.map(f -> new FileInfoResponse(
                    f.getId().toString(),
                    f.getFileName(),
                    f.getStoragePath(),
                    f.getStatus().name(),
                    f.getFileSize(),
                    f.getCreatedAt().toString()
            ));
            
            return ResponseEntity.ok(new PageResponse<>(
                    response.getContent(),
                    response.getNumber(),
                    response.getSize(),
                    response.getTotalElements(),
                    response.getTotalPages()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/files/{fileId}")
    public ResponseEntity<FileDetailResponse> getFile(@PathVariable String fileId) {
        try {
            UUID id = UUID.fromString(fileId);
            var file = ingestService.getFile(id);
            if (file.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            var f = file.get();
            return ResponseEntity.ok(new FileDetailResponse(
                    f.getId().toString(),
                    f.getFileName(),
                    f.getStoragePath(),
                    f.getStatus().name(),
                    f.getFileSize(),
                    f.getContentType(),
                    f.getFileHash(),
                    f.getCreatedAt().toString(),
                    f.getUpdatedAt() != null ? f.getUpdatedAt().toString() : null
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/files/{fileId}/download")
    public ResponseEntity<org.springframework.core.io.Resource> downloadFile(@PathVariable String fileId) {
        try {
            UUID id = UUID.fromString(fileId);
            var file = ingestService.getFile(id);
            if (file.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            var f = file.get();
            InputStream fileStream = storageService.retrieveFile(f.getStoragePath());
            
            org.springframework.core.io.Resource resource = new org.springframework.core.io.InputStreamResource(fileStream);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + f.getFileName() + "\"")
                    .contentType(MediaType.parseMediaType(f.getContentType()))
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @DeleteMapping("/files/{fileId}")
    public ResponseEntity<Void> deleteFile(@PathVariable String fileId) {
        try {
            UUID id = UUID.fromString(fileId);
            ingestService.deleteFile(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    public record IngestResponse(String fileId, String fileName, String status) {}
    public record FileInfoResponse(String fileId, String fileName, String storagePath, String status, Long fileSize, String createdAt) {}
    public record FileDetailResponse(String fileId, String fileName, String storagePath, String status, Long fileSize, String contentType, String fileHash, String createdAt, String updatedAt) {}
    public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {}
}

