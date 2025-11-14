package com.togglegopayments.ack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"com.togglegopayments.ack", "com.togglegopayments.common"})
@EntityScan(basePackages = {"com.togglegopayments.ack.model", "com.togglegopayments.common.model"})
@EnableJpaRepositories(basePackages = {"com.togglegopayments.ack.repository"})
public class AckServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AckServiceApplication.class, args);
    }
}

