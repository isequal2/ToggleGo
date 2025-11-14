package com.togglegopayments.audit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"com.togglegopayments.audit", "com.togglegopayments.common"})
@EntityScan(basePackages = {"com.togglegopayments.audit.model", "com.togglegopayments.common.model"})
@EnableJpaRepositories(basePackages = {"com.togglegopayments.audit.repository"})
public class AuditServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuditServiceApplication.class, args);
    }
}

