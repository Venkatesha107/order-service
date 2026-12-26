package com.venkat.orders;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class AuditService {

    private final OrderJpaRepository repository;

    public AuditService(OrderJpaRepository repository) { this.repository = repository; }


    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void audit(){
        Order order = new Order(99L, "Audit-" + 99, 3, new BigDecimal("354.00"));
        repository.save(order);
    }
}
