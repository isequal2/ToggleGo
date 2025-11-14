package com.togglegopayments.common.event;

public enum EventType {
    INGEST_EVENT("com.togglegopayments.ingest"),
    VALIDATION_SUCCESS("com.togglegopayments.validation.success"),
    VALIDATION_FAILURE("com.togglegopayments.validation.failure"),
    TRANSFORM_SUCCESS("com.togglegopayments.transform.success"),
    TRANSFORM_FAILURE("com.togglegopayments.transform.failure"),
    DISPATCH_COMPLETE("com.togglegopayments.dispatch.complete"),
    DISPATCH_FAILURE("com.togglegopayments.dispatch.failure"),
    RECONCILIATION_EVENT("com.togglegopayments.reconciliation"),
    ACK_RECEIVED("com.togglegopayments.ack.received");
    
    private final String type;
    
    EventType(String type) {
        this.type = type;
    }
    
    public String getType() {
        return type;
    }
}

