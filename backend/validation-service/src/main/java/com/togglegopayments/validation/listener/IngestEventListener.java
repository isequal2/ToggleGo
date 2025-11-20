package com.togglegopayments.validation.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.togglegopayments.common.event.EventPublisher;
import com.togglegopayments.common.event.EventType;
import com.togglegopayments.common.util.TenantContext;
import com.togglegopayments.ingest.service.FileStatusService;
import com.togglegopayments.validation.service.ValidationService;
import io.cloudevents.CloudEvent;
import io.cloudevents.core.format.EventFormat;
import io.cloudevents.core.provider.EventFormatProvider;
import io.cloudevents.jackson.JsonFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class IngestEventListener {
    
    private static final Logger logger = LoggerFactory.getLogger(IngestEventListener.class);
    
    @Autowired
    private ValidationService validationService;
    
    @Autowired
    private EventPublisher eventPublisher;
    
    @Autowired
    private FileStatusService fileStatusService;
    
    @RabbitListener(queues = "validation-queue")
    public void handleIngestEvent(byte[] message) {
        String tenantId = null;
        try {
            EventFormat format = EventFormatProvider.getInstance().resolveFormat(JsonFormat.CONTENT_TYPE);
            CloudEvent event = format.deserialize(message);
            
            tenantId = event.getExtension("tenantid").toString();
            TenantContext.setTenantId(tenantId);
            
            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> payload = mapper.readValue(event.getData().toBytes(), Map.class);
            
            String fileId = (String) payload.get("fileId");
            String storagePath = (String) payload.get("storagePath");
            String contentType = (String) payload.get("contentType");
            
            logger.info("Validating file: {} for tenant: {}", fileId, tenantId);
            
            // Update status to PROCESSING
            if (fileStatusService != null) {
                logger.info("Updating file {} status to PROCESSING", fileId);
                fileStatusService.updateFileStatus(tenantId, fileId, com.togglegopayments.ingest.model.IngestedFile.IngestStatus.PROCESSING);
            } else {
                logger.error("FileStatusService is null! Cannot update file status.");
            }
            
            ValidationService.ValidationResult result = validationService.validateFile(storagePath, contentType);
            
            Map<String, Object> eventPayload = new HashMap<>();
            eventPayload.put("fileId", fileId);
            eventPayload.put("storagePath", storagePath);
            
            if (result.isValid()) {
                eventPayload.put("status", "VALID");
                eventPublisher.publish(EventType.VALIDATION_SUCCESS, tenantId, eventPayload);
                logger.info("Validation successful for file: {}", fileId);
            } else {
                eventPayload.put("status", "INVALID");
                eventPayload.put("error", result.getErrorMessage());
                // Update status to FAILED
                if (fileStatusService != null) {
                    logger.info("Updating file {} status to FAILED due to validation failure", fileId);
                    fileStatusService.updateFileStatus(tenantId, fileId, com.togglegopayments.ingest.model.IngestedFile.IngestStatus.FAILED);
                }
                eventPublisher.publish(EventType.VALIDATION_FAILURE, tenantId, eventPayload);
                logger.warn("Validation failed for file: {} - {}", fileId, result.getErrorMessage());
            }
            
        } catch (Exception e) {
            logger.error("Error processing ingest event", e);
        } finally {
            TenantContext.clear();
        }
    }
}

