package com.togglegopayments.ingest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"com.togglegopayments.ingest", "com.togglegopayments.common"})
@EntityScan(basePackages = {"com.togglegopayments.ingest.model", "com.togglegopayments.common.model"})
@EnableJpaRepositories(basePackages = {"com.togglegopayments.ingest.repository"})
public class IngestServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(IngestServiceApplication.class, args);
    }
}

