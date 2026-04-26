package com.example.deliveryservice.domain;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.example.common.http.kafka.DeliveryAssignedEvent;
import com.example.common.http.kafka.OrderPaidEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeliveryProcessor {
    
    private final DeliveryEntityRepository deliveryEntityRepository;
    private final KafkaTemplate<Long, DeliveryAssignedEvent> deliveryAssignedKafkaTemplate;

    @Value("${delivery-assigned-topic}")
    private String assignedTopicDelivery;  // Убрали final!

    public void processOrderPaid(OrderPaidEvent event) {
        var orderId = event.orderId();
        var found = deliveryEntityRepository.findByOrderId(orderId);
        if (found.isPresent()) {
            return;
        }
        var assigned = assignedDelivery(orderId);
        sendDeliveryAssignedEvent(assigned);
    }

    private void sendDeliveryAssignedEvent(DeliveryEntity assigned) {
        DeliveryAssignedEvent event = DeliveryAssignedEvent.builder()
                .orderId(assigned.getOrderId())
                .courierName(assigned.getCourierName())
                .etaMinutes(assigned.getEtaMinutes())
                .build();
        
        deliveryAssignedKafkaTemplate.send(assignedTopicDelivery, assigned.getOrderId(), event)
                .thenAccept(result -> log.info("Delivery assigned event sent: deliveryId={}", assigned.getId()));
    }

    private DeliveryEntity assignedDelivery(Long orderId) {
        var entity = new DeliveryEntity();
        entity.setOrderId(orderId);
        entity.setCourierName("John");
        entity.setEtaMinutes(30);
        return deliveryEntityRepository.save(entity);
    }
}