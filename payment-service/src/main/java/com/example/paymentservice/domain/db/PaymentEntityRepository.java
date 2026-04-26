package com.example.paymentservice.domain.db;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentEntityRepository  extends JpaRepository<PaymentEntity,Long> {
    
}
