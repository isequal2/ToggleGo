package com.togglegopayments.transform.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.togglegopayments.common.event.EventPublisher;
import com.togglegopayments.common.event.EventType;
import com.togglegopayments.common.util.TenantContext;
import com.togglegopayments.ingest.service.StorageService;
import com.togglegopayments.transform.model.BankMapping;
import com.togglegopayments.transform.repository.BankMappingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.InputStream;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.*;

@Service
public class TransformService {
    
    private static final Logger logger = LoggerFactory.getLogger(TransformService.class);
    
    @Autowired
    private BankMappingRepository mappingRepository;
    
    @Autowired
    private EventPublisher eventPublisher;
    
    @Autowired
    private StorageService storageService;
    
    @Autowired(required = false)
    private com.togglegopayments.ingest.service.FileStatusService fileStatusService;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public TransformResult transform(String fileId, String storagePath, String bankId, Integer mappingVersion) {
        String tenantId = TenantContext.getCurrentTenantId();
        
        try {
            // Update file status to PROCESSING
            if (fileStatusService != null && fileId != null) {
                logger.info("Updating file {} status to PROCESSING", fileId);
                fileStatusService.updateFileStatus(tenantId, fileId, 
                    com.togglegopayments.ingest.model.IngestedFile.IngestStatus.PROCESSING);
            }
            
            // Load mapping
            Optional<BankMapping> mappingOpt;
            if (mappingVersion != null) {
                mappingOpt = mappingRepository.findByTenantIdAndBankIdAndVersionAndIsActiveTrue(tenantId, bankId, mappingVersion);
            } else {
                mappingOpt = mappingRepository.findFirstByTenantIdAndBankIdAndIsActiveTrueOrderByVersionDesc(tenantId, bankId);
            }
            
            if (mappingOpt.isEmpty()) {
                return TransformResult.failure("No active mapping found for bank: " + bankId);
            }
            
            BankMapping mapping = mappingOpt.get();
            
            // Parse mapping definition (JSON)
            @SuppressWarnings("unchecked")
            Map<String, Object> mappingDef = objectMapper.readValue(mapping.getMappingDefinition(), Map.class);
            
            // Apply transformation - parse canonical XML and apply mapping
            String transformedContent = applyMapping(mappingDef, storagePath);
            
            // Store transformed file
            String transformedFileName = fileId + "_" + bankId + ".xml";
            String transformedPath = storageService.storeFile(
                tenantId, 
                transformedFileName, 
                new java.io.ByteArrayInputStream(transformedContent.getBytes(java.nio.charset.StandardCharsets.UTF_8)),
                "application/xml",
                transformedContent.getBytes(java.nio.charset.StandardCharsets.UTF_8).length
            );
            
            Map<String, Object> eventPayload = new HashMap<>();
            eventPayload.put("fileId", fileId);
            eventPayload.put("originalPath", storagePath);
            eventPayload.put("transformedPath", transformedPath);
            eventPayload.put("bankId", bankId);
            eventPayload.put("mappingVersion", mapping.getVersion());
            
            eventPublisher.publish(EventType.TRANSFORM_SUCCESS, tenantId, eventPayload);
            
            return TransformResult.success(transformedPath, transformedContent);
            
        } catch (Exception e) {
            logger.error("Transform error", e);
            // Update file status to FAILED on transform error
            if (fileStatusService != null) {
                try {
                    fileStatusService.updateFileStatus(tenantId, fileId, 
                        com.togglegopayments.ingest.model.IngestedFile.IngestStatus.FAILED);
                } catch (Exception ex) {
                    logger.warn("Failed to update file status", ex);
                }
            }
            return TransformResult.failure("Transform error: " + e.getMessage());
        }
    }
    
    private String applyMapping(Map<String, Object> mappingDef, String storagePath) {
        try {
            // 1. Read the original file from storage
            InputStream fileStream = storageService.retrieveFile(storagePath);
            
            // 2. Parse the PAIN.001 XML
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document sourceDoc = builder.parse(fileStream);
            
            // 3. Extract mapping configuration
            // The mappingDef might be the mappingDefinition object directly, or wrapped
            @SuppressWarnings("unchecked")
            Map<String, Object> mappingConfig;
            if (mappingDef.containsKey("mappingDefinition")) {
                mappingConfig = (Map<String, Object>) mappingDef.get("mappingDefinition");
            } else {
                // If it's stored directly as the mapping definition
                mappingConfig = mappingDef;
            }
            
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> fieldMappings = (List<Map<String, Object>>) mappingConfig.get("fieldMappings");
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> transformations = (List<Map<String, Object>>) mappingConfig.getOrDefault("transformations", Collections.emptyList());
            
            // 4. Extract data from source XML
            Map<String, Object> extractedData = extractDataFromSource(sourceDoc, fieldMappings);
            
            // 5. Apply transformations (prefix, format, etc.)
            applyTransformations(extractedData, transformations);
            
            // 6. Build target XML structure
            Document targetDoc = builder.newDocument();
            buildTargetXml(targetDoc, extractedData, fieldMappings);
            
            // 7. Convert to string
            return documentToString(targetDoc);
            
        } catch (Exception e) {
            logger.error("Failed to apply mapping", e);
            throw new RuntimeException("Transformation failed: " + e.getMessage(), e);
        }
    }
    
    private Map<String, Object> extractDataFromSource(Document sourceDoc, List<Map<String, Object>> fieldMappings) {
        Map<String, Object> data = new HashMap<>();
        
        for (Map<String, Object> mapping : fieldMappings) {
            String fromPath = (String) mapping.get("from");
            String toPath = (String) mapping.get("to");
            Boolean isArray = (Boolean) mapping.getOrDefault("array", false);
            
            if (isArray) {
                // Handle array mappings (e.g., CdtTrfTxInf[])
                List<Map<String, Object>> arrayData = extractArrayData(sourceDoc, fromPath);
                data.put(toPath, arrayData);
            } else {
                // Handle simple field mappings
                String value = extractValue(sourceDoc, fromPath);
                if (value != null) {
                    data.put(toPath, value);
                }
            }
        }
        
        return data;
    }
    
    private String extractValue(Document doc, String path) {
        try {
            String[] parts = path.split("\\.");
            Node node = doc.getDocumentElement();
            
            for (String part : parts) {
                if (node == null) break;
                
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element element = (Element) node;
                    NodeList children = element.getElementsByTagName(part);
                    if (children.getLength() > 0) {
                        node = children.item(0);
                    } else {
                        // Try with namespace
                        node = element.getElementsByTagNameNS("*", part).item(0);
                    }
                } else {
                    break;
                }
            }
            
            if (node != null && node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;
                // Get text content, handling both direct text and nested text nodes
                String text = element.getTextContent();
                if (text != null && !text.trim().isEmpty()) {
                    return text.trim();
                }
                // Check for attributes (e.g., Ccy in InstdAmt)
                if (element.hasAttributes()) {
                    return element.getAttribute("Ccy");
                }
            }
        } catch (Exception e) {
            logger.debug("Failed to extract value from path: {}", path, e);
        }
        return null;
    }
    
    private List<Map<String, Object>> extractArrayData(Document doc, String basePath) {
        List<Map<String, Object>> arrayData = new ArrayList<>();
        
        try {
            // Extract array path (e.g., "CstmrCdtTrfInitn.PmtInf.CdtTrfTxInf[]")
            String arrayPath = basePath.replace("[]", "");
            String[] parts = arrayPath.split("\\.");
            
            // Navigate to the array container
            Node container = doc.getDocumentElement();
            for (int i = 0; i < parts.length - 1; i++) {
                if (container.getNodeType() == Node.ELEMENT_NODE) {
                    Element element = (Element) container;
                    NodeList children = element.getElementsByTagName(parts[i]);
                    if (children.getLength() > 0) {
                        container = children.item(0);
                    } else {
                        container = element.getElementsByTagNameNS("*", parts[i]).item(0);
                    }
                }
            }
            
            // Get all array items
            String arrayItemName = parts[parts.length - 1];
            if (container.getNodeType() == Node.ELEMENT_NODE) {
                Element containerElement = (Element) container;
                NodeList items = containerElement.getElementsByTagName(arrayItemName);
                if (items.getLength() == 0) {
                    items = containerElement.getElementsByTagNameNS("*", arrayItemName);
                }
                
                // Extract data from each item
                for (int i = 0; i < items.getLength(); i++) {
                    Element item = (Element) items.item(i);
                    Map<String, Object> itemData = extractItemData(item, basePath);
                    arrayData.add(itemData);
                }
            }
        } catch (Exception e) {
            logger.debug("Failed to extract array data from path: {}", basePath, e);
        }
        
        return arrayData;
    }
    
    private Map<String, Object> extractItemData(Element item, String basePath) {
        Map<String, Object> itemData = new HashMap<>();
        
        // Extract common fields from CdtTrfTxInf
        extractField(item, "PmtId/EndToEndId", "PaymentId", itemData);
        extractField(item, "Amt/InstdAmt", "Amount", itemData);
        extractField(item, "Cdtr/Nm", "CreditorName", itemData);
        extractField(item, "CdtrAcct/Id/IBAN", "CreditorAccount", itemData);
        
        // Extract currency from InstdAmt attribute
        NodeList amtNodes = item.getElementsByTagName("InstdAmt");
        if (amtNodes.getLength() > 0) {
            Element amtElement = (Element) amtNodes.item(0);
            if (amtElement.hasAttribute("Ccy")) {
                itemData.put("Currency", amtElement.getAttribute("Ccy"));
            }
        }
        
        return itemData;
    }
    
    private void extractField(Element parent, String xpath, String key, Map<String, Object> data) {
        String[] parts = xpath.split("/");
        Node node = parent;
        
        for (String part : parts) {
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;
                NodeList children = element.getElementsByTagName(part);
                if (children.getLength() > 0) {
                    node = children.item(0);
                } else {
                    node = element.getElementsByTagNameNS("*", part).item(0);
                }
            } else {
                return;
            }
        }
        
        if (node != null && node.getNodeType() == Node.ELEMENT_NODE) {
            Element element = (Element) node;
            String text = element.getTextContent();
            if (text != null && !text.trim().isEmpty()) {
                data.put(key, text.trim());
            }
        }
    }
    
    private void applyTransformations(Map<String, Object> data, List<Map<String, Object>> transformations) {
        for (Map<String, Object> transform : transformations) {
            String field = (String) transform.get("field");
            String type = (String) transform.get("type");
            
            if (field.contains("[]")) {
                // Handle array transformations
                String arrayKey = field.substring(0, field.indexOf("["));
                String itemField = field.substring(field.indexOf("].") + 2);
                
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> array = (List<Map<String, Object>>) data.get(arrayKey);
                if (array != null) {
                    for (Map<String, Object> item : array) {
                        applyItemTransformation(item, itemField, type, transform);
                    }
                }
            } else {
                // Handle simple field transformations
                Object value = data.get(field);
                if (value != null) {
                    data.put(field, applyTransformation(value, type, transform));
                }
            }
        }
    }
    
    private void applyItemTransformation(Map<String, Object> item, String field, String type, Map<String, Object> transform) {
        Object value = item.get(field);
        if (value != null) {
            item.put(field, applyTransformation(value, type, transform));
        }
    }
    
    private Object applyTransformation(Object value, String type, Map<String, Object> transform) {
        if ("prefix".equals(type)) {
            String prefix = (String) transform.get("value");
            return prefix + value.toString();
        } else if ("format".equals(type)) {
            String format = (String) transform.get("format");
            if ("0.00".equals(format) && value instanceof String) {
                try {
                    BigDecimal decimal = new BigDecimal(value.toString());
                    DecimalFormat df = new DecimalFormat("0.00");
                    return df.format(decimal);
                } catch (Exception e) {
                    return value;
                }
            }
        }
        return value;
    }
    
    private void buildTargetXml(Document doc, Map<String, Object> data, List<Map<String, Object>> fieldMappings) {
        Element root = doc.createElement("BankPaymentFile");
        doc.appendChild(root);
        
        // Build header
        Element header = doc.createElement("Header");
        root.appendChild(header);
        
        Object messageId = data.get("PaymentFile.Header.MessageId");
        if (messageId != null) {
            Element msgIdElem = doc.createElement("MessageId");
            msgIdElem.setTextContent(messageId.toString());
            header.appendChild(msgIdElem);
        }
        
        Object creationDateTime = data.get("PaymentFile.Header.CreationDateTime");
        if (creationDateTime != null) {
            Element dateElem = doc.createElement("CreationDateTime");
            dateElem.setTextContent(creationDateTime.toString());
            header.appendChild(dateElem);
        }
        
        // Build transactions
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> transactions = (List<Map<String, Object>>) data.get("PaymentFile.Transactions");
        if (transactions != null && !transactions.isEmpty()) {
            Element transactionsElem = doc.createElement("Transactions");
            root.appendChild(transactionsElem);
            
            for (Map<String, Object> transaction : transactions) {
                Element transactionElem = doc.createElement("Transaction");
                transactionsElem.appendChild(transactionElem);
                
                addElement(doc, transactionElem, "PaymentId", transaction.get("PaymentId"));
                addElement(doc, transactionElem, "Amount", transaction.get("Amount"));
                addElement(doc, transactionElem, "Currency", transaction.get("Currency"));
                addElement(doc, transactionElem, "CreditorName", transaction.get("CreditorName"));
                addElement(doc, transactionElem, "CreditorAccount", transaction.get("CreditorAccount"));
            }
        }
    }
    
    private void addElement(Document doc, Element parent, String name, Object value) {
        if (value != null) {
            Element elem = doc.createElement(name);
            elem.setTextContent(value.toString());
            parent.appendChild(elem);
        }
    }
    
    private String documentToString(Document doc) {
        try {
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
            
            DOMSource source = new DOMSource(doc);
            StringWriter writer = new StringWriter();
            StreamResult result = new StreamResult(writer);
            transformer.transform(source, result);
            
            return writer.toString();
        } catch (Exception e) {
            logger.error("Failed to convert document to string", e);
            throw new RuntimeException("Failed to serialize XML", e);
        }
    }
    
    public static class TransformResult {
        private final boolean success;
        private final String transformedPath;
        private final String transformedContent;
        private final String errorMessage;
        
        private TransformResult(boolean success, String transformedPath, String transformedContent, String errorMessage) {
            this.success = success;
            this.transformedPath = transformedPath;
            this.transformedContent = transformedContent;
            this.errorMessage = errorMessage;
        }
        
        public static TransformResult success(String transformedPath, String transformedContent) {
            return new TransformResult(true, transformedPath, transformedContent, null);
        }
        
        public static TransformResult failure(String errorMessage) {
            return new TransformResult(false, null, null, errorMessage);
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public String getTransformedPath() {
            return transformedPath;
        }
        
        public String getTransformedContent() {
            return transformedContent;
        }
        
        public String getErrorMessage() {
            return errorMessage;
        }
    }
}

