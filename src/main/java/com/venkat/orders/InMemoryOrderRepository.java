package com.venkat.orders;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

/**
 * Your TestRepo, renamed. A real database comes later.
 *
 * TODO 1: make this a Spring bean.
 *   Which of @Component / @Service / @Repository fits a data-access class?
 *   (They all do the same thing — pick the one that reads correctly.)
 */
@Repository
public class InMemoryOrderRepository implements OrderRepository {

    // ConcurrentHashMap because a web server handles requests on many threads.
    // Day 7 is already paying off.
    private final Map<Long, Order> store = new ConcurrentHashMap<>();

    @Override public void save(Order order)            { store.put(order.getId(), order); }
    @Override public Optional<Order> findById(Long id)  { return Optional.ofNullable(store.get(id)); }
    @Override public List<Order> findAll()              { return List.copyOf(store.values()); }
}
