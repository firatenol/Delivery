package com.example.orderservice.domain;


import java.math.BigDecimal;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.common.http.kafka.DeliveryAssignedEvent;
import com.example.common.http.kafka.OrderPaidEvent;
import com.example.common.http.order.CreateOrderRequestDto;
import com.example.common.http.order.OrderStatus;
import com.example.common.http.payment.CreatePaymentRequestDto;
import com.example.common.http.payment.CreatePaymentResponseDto;
import com.example.common.http.payment.PaymentStatus;
import com.example.orderservice.api.OrderPaymentRequest;
import com.example.orderservice.domain.db.OrderEntity;
import com.example.orderservice.domain.db.OrderEntityMapper;
import com.example.orderservice.domain.db.OrderItemEntity;
import com.example.orderservice.domain.db.OrderJpaRepository;
import com.example.orderservice.external.PaymentHttpClient;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
@Slf4j
@RequiredArgsConstructor
@Service
public class OrderProcessor {
    private final PaymentHttpClient paymentHttpClient;
    private final OrderEntityMapper orderEntityMapper;
    private final OrderJpaRepository orderItemJpaRepository;
    private final KafkaTemplate<Long,OrderPaidEvent> kafkaTemplate;
    
    @Value("${order-paid-topic}")
    private String orderPaidTopic;
    

    public OrderEntity create(CreateOrderRequestDto request){
        var entity = orderEntityMapper.toEntity(request);
        calculatePricingForOrder(entity);
        entity.setOrderStatus(OrderStatus.PENDING_PAYMENT);
        return orderItemJpaRepository.save(entity);
    }

    public OrderEntity getOrderOrThrow(Long id){
        var orderItemEntityOptional = orderItemJpaRepository.findById(id);
        return orderItemEntityOptional.orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Entity with id '%s' not found".formatted(id)));
    }

    //TODO: Убрать рандом
    private void calculatePricingForOrder(OrderEntity entity){
        BigDecimal totalprice = BigDecimal.ZERO;
        for(OrderItemEntity item: entity.getItems()){
            var randomPrice = ThreadLocalRandom.current().nextDouble(100,5000);
            item.setPriceAtPurchase(BigDecimal.valueOf(randomPrice));
            totalprice = item.getPriceAtPurchase().multiply(BigDecimal.valueOf(item.getQuantity())).add(totalprice);
        }
        entity.setTotalAmount(totalprice);
    }

    public OrderEntity processPayment(Long id,CreatePaymentRequestDto request){
        var entity = getOrderOrThrow(id);
        if(!entity.getOrderStatus().equals(OrderStatus.PENDING_PAYMENT)){
            throw new RuntimeException("Order must be in status PENDING_PAYMENT");
        }
        var response = paymentHttpClient.createPayment(CreatePaymentRequestDto.builder().orderId(id).paymentMethod(request.paymentMethod()).amount(entity.getTotalAmount()).build() );
        if(response.paymentStatus().equals(PaymentStatus.PAYMENT_SUCCEEDED)){
            entity.setOrderStatus(OrderStatus.PAYMENT_FAILD);
        }else{
            entity.setOrderStatus(OrderStatus.PAID);
        }
        sendOrderPaidEvent(entity,response);
        return orderItemJpaRepository.save(entity);
    }

    private void sendOrderPaidEvent(OrderEntity entity,CreatePaymentResponseDto paymentResponseDto) {
        kafkaTemplate.send(orderPaidTopic,entity.getId(),OrderPaidEvent.builder().
                                                            orderId(entity.getId()).amount(entity.getTotalAmount()).
                                                            paymentMethod(paymentResponseDto.paymentMethod()).paymentId(paymentResponseDto.paymentId()).
                                                            build());
    }

    public void processDeliveryAssigned(DeliveryAssignedEvent event) {
        var order = getOrderOrThrow(event.orderId());
        if(!order.getOrderStatus().equals(OrderStatus.PAID)){
            processIncorrectState(order);
            return;
        }
        order.setOrderStatus(OrderStatus.PENDING_DELIVERY);
        order.setCourierName(event.courierName());
        order.setEtaMinutes(event.etaMinutes());
        orderItemJpaRepository.save(order);
    }

    private void processIncorrectState(OrderEntity order){
        if(order.getOrderStatus().equals(OrderStatus.PENDING_DELIVERY)){
            log.info("Order delivery already processed: orderId={}",order.getId());
            return;
        }else if(!order.getOrderStatus().equals(OrderStatus.PAID)){
            log.error("Order have incorrect state");
            return;
        }
    }

}
