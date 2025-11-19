package com.togglegopayments.monolith;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Monolithic application combining all microservices into a single deployable unit.
 * 
 * This allows running all services in a single JVM, reducing infrastructure costs
 * while maintaining modular code organization. Services can be split into separate
 * microservices later if needed.
 */
@SpringBootApplication(scanBasePackages = {
    "com.togglegopayments.monolith",
    "com.togglegopayments.ingest",
    "com.togglegopayments.validation",
    "com.togglegopayments.transform",
    "com.togglegopayments.dispatch",
    "com.togglegopayments.ack",
    "com.togglegopayments.reconcile",
    "com.togglegopayments.admin",
    "com.togglegopayments.audit",
    "com.togglegopayments.observability",
    "com.togglegopayments.common"
})
@EntityScan(basePackages = {
    "com.togglegopayments.ingest.model",
    "com.togglegopayments.transform.model",
    "com.togglegopayments.ack.model",
    "com.togglegopayments.reconcile.model",
    "com.togglegopayments.admin.model",
    "com.togglegopayments.audit.model",
    "com.togglegopayments.common.model"
})
@EnableJpaRepositories(basePackages = {
    "com.togglegopayments.ingest.repository",
    "com.togglegopayments.transform.repository",
    "com.togglegopayments.ack.repository",
    "com.togglegopayments.reconcile.repository",
    "com.togglegopayments.admin.repository",
    "com.togglegopayments.audit.repository"
})
public class MonolithApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(MonolithApplication.class, args);
    }
}

