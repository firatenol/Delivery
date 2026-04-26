package com.example.orderservice.api;

import com.example.common.http.payment.PaymentMethod;

public record OrderPaymentRequest(
    PaymentMethod paymentMethod
) {
    
}
