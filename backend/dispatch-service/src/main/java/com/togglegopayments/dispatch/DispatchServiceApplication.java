package com.togglegopayments.dispatch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.togglegopayments.dispatch", "com.togglegopayments.common"})
public class DispatchServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(DispatchServiceApplication.class, args);
    }
}

