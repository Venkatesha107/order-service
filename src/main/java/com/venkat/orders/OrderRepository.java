package com.venkat.orders;

import java.util.List;
import java.util.Optional;

/** The interface OrderService depends on — not a concrete class. DIP, as before. */
public interface OrderRepository {
    void save(Order order);
    Optional<Order> findById(Long id);
    List<Order> findAll();
}
