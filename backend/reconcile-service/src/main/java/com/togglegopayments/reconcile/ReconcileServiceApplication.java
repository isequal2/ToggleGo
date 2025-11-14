package com.togglegopayments.reconcile;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"com.togglegopayments.reconcile", "com.togglegopayments.common"})
@EntityScan(basePackages = {"com.togglegopayments.reconcile.model", "com.togglegopayments.common.model"})
@EnableJpaRepositories(basePackages = {"com.togglegopayments.reconcile.repository"})
public class ReconcileServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ReconcileServiceApplication.class, args);
    }
}

