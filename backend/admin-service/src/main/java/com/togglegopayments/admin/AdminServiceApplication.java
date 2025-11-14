package com.togglegopayments.admin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"com.togglegopayments.admin", "com.togglegopayments.common"})
@EntityScan(basePackages = {"com.togglegopayments.admin.model", "com.togglegopayments.common.model"})
@EnableJpaRepositories(basePackages = {"com.togglegopayments.admin.repository"})
public class AdminServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(AdminServiceApplication.class, args);
    }
}

