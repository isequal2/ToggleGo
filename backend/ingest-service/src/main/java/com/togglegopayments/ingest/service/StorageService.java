package com.togglegopayments.ingest.service;

import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.GetObjectArgs;
import io.minio.RemoveObjectArgs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.UUID;

@Service
public class StorageService {
    
    private static final Logger logger = LoggerFactory.getLogger(StorageService.class);
    
    private final MinioClient minioClient;
    private final String bucketName;
    
    public StorageService(
            @Value("${storage.minio.endpoint:http://localhost:9000}") String endpoint,
            @Value("${storage.minio.access-key:minioadmin}") String accessKey,
            @Value("${storage.minio.secret-key:minioadmin}") String secretKey,
            @Value("${storage.bucket-name:payments}") String bucketName) {
        this.bucketName = bucketName;
        this.minioClient = MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
        
        initializeBucket();
    }
    
    private void initializeBucket() {
        try {
            if (!minioClient.bucketExists(io.minio.BucketExistsArgs.builder()
                    .bucket(bucketName)
                    .build())) {
                minioClient.makeBucket(io.minio.MakeBucketArgs.builder()
                        .bucket(bucketName)
                        .build());
                logger.info("Created bucket: {}", bucketName);
            }
        } catch (Exception e) {
            logger.error("Failed to initialize bucket", e);
            throw new RuntimeException("Storage initialization failed", e);
        }
    }
    
    public String storeFile(String tenantId, String fileName, InputStream inputStream, String contentType, long size) {
        String objectName = String.format("%s/%s/%s", tenantId, UUID.randomUUID(), fileName);
        
        try {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .stream(inputStream, size, -1)
                    .contentType(contentType)
                    .build());
            
            logger.info("Stored file: {} for tenant: {}", objectName, tenantId);
            return objectName;
        } catch (Exception e) {
            logger.error("Failed to store file", e);
            throw new RuntimeException("File storage failed", e);
        }
    }
    
    public InputStream retrieveFile(String storagePath) {
        try {
            return minioClient.getObject(GetObjectArgs.builder()
                    .bucket(bucketName)
                    .object(storagePath)
                    .build());
        } catch (Exception e) {
            logger.error("Failed to retrieve file: {}", storagePath, e);
            throw new RuntimeException("File retrieval failed", e);
        }
    }
    
    public void deleteFile(String storagePath) {
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(bucketName)
                    .object(storagePath)
                    .build());
            logger.info("Deleted file from storage: {}", storagePath);
        } catch (Exception e) {
            logger.error("Failed to delete file: {}", storagePath, e);
            throw new RuntimeException("File deletion failed", e);
        }
    }
}

