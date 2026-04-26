package com.example.orderservice.api;

import org.springframework.web.bind.annotation.*;

import com.example.orderservice.domain.OrderProcessor;
import com.example.orderservice.domain.db.OrderEntityMapper;
import com.example.common.http.order.OrderDto;
import com.example.common.http.payment.CreatePaymentRequestDto;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderEntityMapper orderEntityMapper;
    private final OrderProcessor orderProcessor;

    @PostMapping("/{id}/pay")
    public OrderDto payOrder(@PathVariable Long id,@RequestBody CreatePaymentRequestDto request) {
        var entity = orderProcessor.processPayment(id,request);
        return orderEntityMapper.tOrderDto(entity);
    }
    
    @GetMapping("/{id}")
    public OrderDto getOne(@PathVariable Long id) {
        var found = orderProcessor.getOrderOrThrow(id);
        return orderEntityMapper.tOrderDto(found);
    }
}