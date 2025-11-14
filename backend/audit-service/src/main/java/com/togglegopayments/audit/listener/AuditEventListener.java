package com.togglegopayments.audit.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.togglegopayments.audit.model.AuditLog;
import com.togglegopayments.audit.service.AuditService;
import com.togglegopayments.common.event.EventType;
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
public class AuditEventListener {
    
    private static final Logger logger = LoggerFactory.getLogger(AuditEventListener.class);
    
    @Autowired
    private AuditService auditService;
    
    @RabbitListener(queues = "audit-queue")
    public void handleAuditEvent(byte[] message) {
        try {
            EventFormat format = EventFormatProvider.getInstance().resolveFormat(JsonFormat.CONTENT_TYPE);
            CloudEvent event = format.deserialize(message);
            
            String eventType = event.getType();
            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> payload = mapper.readValue(event.getData().toBytes(), Map.class);
            
            // Map event types to audit action types
            AuditLog.ActionType actionType = mapEventTypeToActionType(eventType);
            String fileId = (String) payload.get("fileId");
            
            if (actionType != null && fileId != null) {
                AuditLog.Result result = eventType.contains("failure") || eventType.contains("FAILURE") 
                    ? AuditLog.Result.FAILURE 
                    : AuditLog.Result.SUCCESS;
                
                auditService.logFileProcessing(fileId, actionType, payload, result);
            }
            
        } catch (Exception e) {
            logger.error("Error processing audit event", e);
        }
    }
    
    private AuditLog.ActionType mapEventTypeToActionType(String eventType) {
        if (eventType.contains("ingest")) {
            return AuditLog.ActionType.FILE_INGESTED;
        } else if (eventType.contains("validation")) {
            return AuditLog.ActionType.FILE_VALIDATED;
        } else if (eventType.contains("transform")) {
            return AuditLog.ActionType.FILE_TRANSFORMED;
        } else if (eventType.contains("dispatch")) {
            return AuditLog.ActionType.FILE_DISPATCHED;
        } else if (eventType.contains("reconciliation")) {
            return AuditLog.ActionType.PAYMENT_RECONCILED;
        }
        return null;
    }
}

