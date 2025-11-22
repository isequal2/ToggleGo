package com.togglegopayments.transform.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.togglegopayments.common.util.TenantContext;
import com.togglegopayments.ingest.model.IngestedFile;
import com.togglegopayments.ingest.service.FileStatusService;
import com.togglegopayments.transform.model.TransformationRecord;
import com.togglegopayments.transform.repository.TransformationRecordRepository;
import io.cloudevents.CloudEvent;
import io.cloudevents.core.format.EventFormat;
import io.cloudevents.core.provider.EventFormatProvider;
import io.cloudevents.jackson.JsonFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Component
public class TransformSuccessEventListener {
    
    private static final Logger logger = LoggerFactory.getLogger(TransformSuccessEventListener.class);
    
    @Autowired(required = false)
    private FileStatusService fileStatusService;
    
    @Autowired
    private TransformationRecordRepository transformationRecordRepository;
    
    @RabbitListener(queues = "transform-queue")
    @Transactional
    public void handleTransformSuccessEvent(byte[] message) {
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
            String originalPath = (String) payload.get("originalPath");
            String bankId = (String) payload.get("bankId");
            Object mappingVersionObj = payload.get("mappingVersion");
            Integer mappingVersion = mappingVersionObj != null ? 
                (mappingVersionObj instanceof Integer ? (Integer) mappingVersionObj : Integer.valueOf(mappingVersionObj.toString())) : null;
            
            logger.info("Transform success event received for file: {} with bank: {} for tenant: {}", fileId, bankId, tenantId);
            
            // Update file status to TRANSFORMED
            if (fileStatusService != null && fileId != null && tenantId != null) {
                logger.info("Updating file {} status to TRANSFORMED", fileId);
                fileStatusService.updateFileStatus(tenantId, fileId, IngestedFile.IngestStatus.TRANSFORMED);
            } else {
                logger.warn("FileStatusService is null or missing fileId/tenantId. Cannot update file status.");
            }
            
            // Create or update transformation record
            if (fileId != null && tenantId != null) {
                TransformationRecord record = new TransformationRecord();
                record.setTenantId(tenantId);
                record.setSourceFileId(fileId);
                record.setSourceStoragePath(originalPath != null ? originalPath : "");
                record.setTransformedStoragePath(transformedPath);
                record.setBankId(bankId != null ? bankId : "");
                record.setMappingVersion(mappingVersion);
                record.setStatus(TransformationRecord.TransformationStatus.COMPLETED);
                
                transformationRecordRepository.save(record);
                logger.info("Created transformation record for file: {} with bank: {}", fileId, bankId);
            }
            
        } catch (Exception e) {
            logger.error("Error processing transform success event", e);
        } finally {
            TenantContext.clear();
        }
    }
}

