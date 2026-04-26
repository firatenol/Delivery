package com.example.common.http.kafka;

import lombok.Builder;

@Builder
public record DeliveryAssignedEvent(
    Long orderId,
    String courierName,
    Integer etaMinutes
) {
    
}
