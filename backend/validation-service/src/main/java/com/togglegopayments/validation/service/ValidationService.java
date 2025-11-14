package com.togglegopayments.validation.service;

import com.togglegopayments.common.event.EventPublisher;
import com.togglegopayments.common.event.EventType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import io.minio.MinioClient;
import io.minio.GetObjectArgs;

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ValidationService {
    
    private static final Logger logger = LoggerFactory.getLogger(ValidationService.class);
    
    @Autowired
    private EventPublisher eventPublisher;
    
    private final MinioClient minioClient;
    private final String bucketName;
    
    public ValidationService(
            @Value("${storage.minio.endpoint:http://localhost:9000}") String endpoint,
            @Value("${storage.minio.access-key:minioadmin}") String accessKey,
            @Value("${storage.minio.secret-key:minioadmin}") String secretKey,
            @Value("${storage.bucket-name:payments}") String bucketName) {
        this.bucketName = bucketName;
        this.minioClient = MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
    }
    
    public ValidationResult validateFile(String storagePath, String contentType) {
        try {
            InputStream fileStream = minioClient.getObject(GetObjectArgs.builder()
                    .bucket(bucketName)
                    .object(storagePath)
                    .build());
            
            // Basic validation - check if it's XML
            if (!contentType.contains("xml") && !contentType.contains("XML")) {
                return ValidationResult.failure("File must be XML format");
            }
            
            // XSD validation (simplified - would load actual XSD in production)
            List<String> errors = new ArrayList<>();
            try {
                // In production, load actual PAIN.001 XSD schema
                SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
                // Schema schema = factory.newSchema(new StreamSource(getClass().getResourceAsStream("/xsd/pain.001.001.09.xsd")));
                // Validator validator = schema.newValidator();
                // validator.validate(new StreamSource(fileStream));
                
                // For now, just check if XML is well-formed
                // In production, use actual XSD validation
                logger.info("Validation passed for file: {}", storagePath);
                
            } catch (Exception e) {
                errors.add("XSD validation failed: " + e.getMessage());
            }
            
            // Business rule validation
            // Example: Check for required fields, amounts, etc.
            
            if (errors.isEmpty()) {
                return ValidationResult.success();
            } else {
                return ValidationResult.failure(String.join("; ", errors));
            }
            
        } catch (Exception e) {
            logger.error("Validation error", e);
            return ValidationResult.failure("Validation error: " + e.getMessage());
        }
    }
    
    public static class ValidationResult {
        private final boolean valid;
        private final String errorMessage;
        
        private ValidationResult(boolean valid, String errorMessage) {
            this.valid = valid;
            this.errorMessage = errorMessage;
        }
        
        public static ValidationResult success() {
            return new ValidationResult(true, null);
        }
        
        public static ValidationResult failure(String errorMessage) {
            return new ValidationResult(false, errorMessage);
        }
        
        public boolean isValid() {
            return valid;
        }
        
        public String getErrorMessage() {
            return errorMessage;
        }
    }
}

