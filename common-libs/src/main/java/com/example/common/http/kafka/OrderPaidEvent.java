package com.example.common.http.kafka;

import java.math.BigDecimal;

import com.example.common.http.payment.PaymentMethod;

import lombok.Builder;
@Builder
public record OrderPaidEvent(
    Long orderId,
    Long paymentId,
    BigDecimal amount,
    PaymentMethod paymentMethod
) {
    
}
