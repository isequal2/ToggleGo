package com.togglegopayments.common.event;

import io.cloudevents.CloudEvent;
import io.cloudevents.core.builder.CloudEventBuilder;
import io.cloudevents.core.format.EventFormat;
import io.cloudevents.core.provider.EventFormatProvider;
import io.cloudevents.jackson.JsonFormat;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class EventPublisher {
    
    @Autowired
    private RabbitTemplate rabbitTemplate;
    
    @Value("${spring.rabbitmq.exchange:payments-exchange}")
    private String exchange;
    
    public void publish(EventType eventType, String tenantId, Object payload) {
        CloudEvent event = CloudEventBuilder.v1()
                .withId(UUID.randomUUID().toString())
                .withType(eventType.getType())
                .withSource(URI.create("togglegopayments://" + eventType.name().toLowerCase()))
                .withTime(OffsetDateTime.now())
                .withDataContentType("application/json")
                .withExtension("tenantid", tenantId)
                .withData(serializePayload(payload))
                .build();
        
        EventFormat format = EventFormatProvider.getInstance().resolveFormat(JsonFormat.CONTENT_TYPE);
        byte[] serialized = format.serialize(event);
        
        rabbitTemplate.convertAndSend(exchange, eventType.getType(), serialized);
    }
    
    private byte[] serializePayload(Object payload) {
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            return mapper.writeValueAsBytes(payload);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize event payload", e);
        }
    }
}

