package com.venkat.orders;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class CheckoutLabService {
    public AuditService service;
    public OrderJpaRepository repository;

    public CheckoutLabService(AuditService service, OrderJpaRepository repository){
        this.service=service;
        this.repository=repository;
    }

    @Transactional
    public void placeViaThis() {
        this.audit();                    // same class → bypasses the proxy
        throw new RuntimeException("boom");
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void audit() {                // the annotation that's about to be ignored
        repository.save(new Order(99L, "Audit-99", 3, new BigDecimal("354.00")));
    }

    @Transactional
    public void placeViaBean() {
        service.audit();                 // different bean → goes through its proxy
        throw new RuntimeException("boom");
    }


}
