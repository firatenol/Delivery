package com.example.paymentservice.domain;

import org.springframework.stereotype.Service;

import com.example.common.http.payment.CreatePaymentRequestDto;
import com.example.common.http.payment.CreatePaymentResponseDto;
import com.example.common.http.payment.PaymentMethod;
import com.example.common.http.payment.PaymentStatus;
import com.example.paymentservice.domain.db.PaymentEntityMapper;
import com.example.paymentservice.domain.db.PaymentEntityRepository;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@AllArgsConstructor
public class PaymentService {
    private final PaymentEntityRepository repository;
    private final PaymentEntityMapper mapper;

    public CreatePaymentResponseDto makePayment(CreatePaymentRequestDto requestDto){
        var found = repository.findById(requestDto.orderId());
        if(found.isPresent()){
            return mapper.toResponseDto(found.get());
        }
        var entity = mapper.toEntity(requestDto);
        var status = requestDto.paymentMethod().equals(PaymentMethod.QR)? PaymentStatus.PAYMENT_FAILD : PaymentStatus.PAYMENT_SUCCEEDED;
        entity.setPaymentStatus(status);
        var savedEntity = repository.save(entity);
        return mapper.toResponseDto(savedEntity);

    }
}
