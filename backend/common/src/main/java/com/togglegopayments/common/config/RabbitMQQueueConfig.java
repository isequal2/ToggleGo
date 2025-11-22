package com.togglegopayments.common.config;

import org.springframework.amqp.core.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQQueueConfig {
    
    @Bean(name = "validationQueue")
    public Queue validationQueue() {
        return QueueBuilder.durable("validation-queue").build();
    }
    
    @Bean(name = "dispatchQueue")
    public Queue dispatchQueue() {
        return QueueBuilder.durable("dispatch-queue").build();
    }
    
    @Bean(name = "reconcileQueue")
    public Queue reconcileQueue() {
        return QueueBuilder.durable("reconcile-queue").build();
    }
    
    @Bean(name = "auditQueue")
    public Queue auditQueue() {
        return QueueBuilder.durable("audit-queue").build();
    }
    
    @Bean(name = "transformQueue")
    public Queue transformQueue() {
        return QueueBuilder.durable("transform-queue").build();
    }
    
    @Bean
    public Binding validationBinding(@Qualifier("validationQueue") Queue queue, TopicExchange paymentsExchange) {
        return BindingBuilder.bind(queue)
                .to(paymentsExchange)
                .with("com.togglegopayments.ingest");
    }
    
    @Bean
    public Binding transformBinding(@Qualifier("transformQueue") Queue queue, TopicExchange paymentsExchange) {
        return BindingBuilder.bind(queue)
                .to(paymentsExchange)
                .with("com.togglegopayments.transform.success");
    }
    
    @Bean
    public Binding dispatchBinding(@Qualifier("dispatchQueue") Queue queue, TopicExchange paymentsExchange) {
        return BindingBuilder.bind(queue)
                .to(paymentsExchange)
                .with("com.togglegopayments.transform.success");
    }
    
    @Bean
    public Binding reconcileBinding(@Qualifier("reconcileQueue") Queue queue, TopicExchange paymentsExchange) {
        return BindingBuilder.bind(queue)
                .to(paymentsExchange)
                .with("com.togglegopayments.ack.received");
    }
    
    @Bean
    public Binding auditBinding(@Qualifier("auditQueue") Queue queue, TopicExchange paymentsExchange) {
        return BindingBuilder.bind(queue)
                .to(paymentsExchange)
                .with("#"); // Listen to all events for audit
    }
}
