package com.togglegopayments.monolith.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;

@Configuration
@ComponentScan(
    basePackages = {
        "com.togglegopayments.ingest",
        "com.togglegopayments.validation",
        "com.togglegopayments.transform",
        "com.togglegopayments.dispatch",
        "com.togglegopayments.ack",
        "com.togglegopayments.reconcile",
        "com.togglegopayments.admin",
        "com.togglegopayments.audit",
        "com.togglegopayments.observability"
    },
    excludeFilters = @ComponentScan.Filter(
        type = FilterType.REGEX,
        pattern = ".*ServiceApplication"
    )
)
public class MonolithConfig {
}

