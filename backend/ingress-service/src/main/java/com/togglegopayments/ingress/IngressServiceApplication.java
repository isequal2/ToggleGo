package com.togglegopayments.ingress;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.togglegopayments.ingress", "com.togglegopayments.common"})
public class IngressServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(IngressServiceApplication.class, args);
    }
}

