package com.togglegopayments.validation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication(scanBasePackages = {"com.togglegopayments.validation", "com.togglegopayments.common"})
@EntityScan(basePackages = {"com.togglegopayments.common.model"})
public class ValidationServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(ValidationServiceApplication.class, args);
    }
}

