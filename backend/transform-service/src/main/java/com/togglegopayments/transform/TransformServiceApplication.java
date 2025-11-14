package com.togglegopayments.transform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"com.togglegopayments.transform", "com.togglegopayments.common"})
@EntityScan(basePackages = {"com.togglegopayments.transform.model", "com.togglegopayments.common.model"})
@EnableJpaRepositories(basePackages = {"com.togglegopayments.transform.repository"})
public class TransformServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(TransformServiceApplication.class, args);
    }
}

