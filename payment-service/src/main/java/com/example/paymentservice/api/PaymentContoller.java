package com.example.paymentservice.api;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.common.http.payment.CreatePaymentRequestDto;
import com.example.common.http.payment.CreatePaymentResponseDto;
import com.example.paymentservice.domain.PaymentService;

import lombok.AllArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/payments")
@AllArgsConstructor
public class PaymentContoller {

    private final PaymentService service;


    @PostMapping("path")
    public CreatePaymentResponseDto createPayment(@RequestBody CreatePaymentRequestDto requestDto) {
        return service.makePayment(requestDto);
    }
    
}
