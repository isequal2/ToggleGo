package com.togglegopayments.dispatch.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.togglegopayments.common.event.EventPublisher;
import com.togglegopayments.common.event.EventType;
import com.togglegopayments.common.util.TenantContext;
import com.togglegopayments.dispatch.service.DispatchService;
import com.togglegopayments.ingest.model.IngestedFile;
import com.togglegopayments.ingest.service.FileStatusService;
import io.cloudevents.CloudEvent;
import io.cloudevents.core.format.EventFormat;
import io.cloudevents.core.provider.EventFormatProvider;
import io.cloudevents.jackson.JsonFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class TransformEventListener {
    
    private static final Logger logger = LoggerFactory.getLogger(TransformEventListener.class);
    
    @Autowired
    private DispatchService dispatchService;
    
    @Autowired
    private EventPublisher eventPublisher;
    
    @Autowired
    private FileStatusService fileStatusService;
    
    @RabbitListener(queues = "dispatch-queue")
    public void handleTransformEvent(byte[] message) {
        String tenantId = null;
        try {
            EventFormat format = EventFormatProvider.getInstance().resolveFormat(JsonFormat.CONTENT_TYPE);
            CloudEvent event = format.deserialize(message);
            
            tenantId = event.getExtension("tenantid") != null 
                ? event.getExtension("tenantid").toString() 
                : null;
            if (tenantId != null) {
                TenantContext.setTenantId(tenantId);
            }
            
            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> payload = mapper.readValue(event.getData().toBytes(), Map.class);
            
            String fileId = (String) payload.get("fileId");
            String transformedPath = (String) payload.get("transformedPath");
            String bankId = (String) payload.get("bankId");
            
            logger.info("Dispatching file: {} to bank: {} for tenant: {}", fileId, bankId, tenantId);
            
            DispatchService.DispatchResult result = dispatchService.dispatch(fileId, transformedPath, bankId, "SFTP");
            
            Map<String, Object> eventPayload = new java.util.HashMap<>();
            eventPayload.put("fileId", fileId);
            eventPayload.put("bankId", bankId);
            
            if (result.isSuccess()) {
                // Update file status to TRANSFORMED (file was already transformed, dispatch is just sending it)
                if (fileId != null && tenantId != null) {
                    fileStatusService.updateFileStatus(tenantId, fileId, IngestedFile.IngestStatus.TRANSFORMED);
                }
                eventPayload.put("status", "SUCCESS");
                eventPayload.put("receiptId", result.getReceiptId());
                eventPublisher.publish(EventType.DISPATCH_COMPLETE, tenantId, eventPayload);
                logger.info("Dispatch successful for file: {}", fileId);
            } else {
                // Update file status to FAILED
                if (fileId != null && tenantId != null) {
                    fileStatusService.updateFileStatus(tenantId, fileId, IngestedFile.IngestStatus.FAILED);
                }
                eventPayload.put("status", "FAILED");
                eventPayload.put("error", result.getMessage());
                eventPublisher.publish(EventType.DISPATCH_FAILURE, tenantId, eventPayload);
                logger.error("Dispatch failed for file: {} - {}", fileId, result.getMessage());
            }
            
        } catch (Exception e) {
            logger.error("Error processing transform event", e);
        } finally {
            TenantContext.clear();
        }
    }
}

