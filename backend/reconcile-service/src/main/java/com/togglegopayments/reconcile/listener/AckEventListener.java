package com.togglegopayments.reconcile.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.togglegopayments.common.event.EventType;
import com.togglegopayments.reconcile.service.ReconcileService;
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
public class AckEventListener {
    
    private static final Logger logger = LoggerFactory.getLogger(AckEventListener.class);
    
    @Autowired
    private ReconcileService reconcileService;
    
    @RabbitListener(queues = "reconcile-queue")
    public void handleAckEvent(byte[] message) {
        try {
            EventFormat format = EventFormatProvider.getInstance().resolveFormat(JsonFormat.CONTENT_TYPE);
            CloudEvent event = format.deserialize(message);
            
            String tenantId = event.getExtension("tenantid").toString();
            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> payload = mapper.readValue(event.getData().toBytes(), Map.class);
            
            String ackFileId = (String) payload.get("ackFileId");
            Map<String, Object> parsedData = (Map<String, Object>) payload.get("parsedData");
            
            logger.info("Reconciling acknowledgment: {} for tenant: {}", ackFileId, tenantId);
            
            // In production, would fetch original file ID from parsed data
            String originalFileId = (String) parsedData.get("originalFileId");
            if (originalFileId != null) {
                reconcileService.reconcilePayment(originalFileId, ackFileId, parsedData);
            }
            
        } catch (Exception e) {
            logger.error("Error processing acknowledgment event", e);
        }
    }
}

