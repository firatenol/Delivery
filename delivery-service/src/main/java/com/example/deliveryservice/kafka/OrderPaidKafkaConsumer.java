package com.example.deliveryservice.kafka;

import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.KafkaListener;

import com.example.common.http.kafka.OrderPaidEvent;
import com.example.deliveryservice.domain.DeliveryProcessor;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class OrderPaidKafkaConsumer {
    
    private final DeliveryProcessor deliveryProcessor;

    @KafkaListener(
            topics = "${order-paid-topic}", 
            containerFactory = "orderPaidEventListenerFactory" 
    )
    public void listen(OrderPaidEvent event) {
        deliveryProcessor.processOrderPaid(event);
    }
}