package com.venkat.orders;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * An ADAPTER: your own OrderRepository port, implemented over Spring Data.
 *
 * Why not make OrderRepository extend JpaRepository directly? Because then every
 * caller depends on Spring Data's 30-odd methods, and OrderService can no longer
 * be tested against a HashMap. The port stays yours and stays tiny; this class is
 * the only thing in the app that knows JPA exists.
 *
 * That is the Dependency Inversion Principle from Day 2, still holding on Day 21.
 *
 * @Primary: there are now three OrderRepository beans (this one and the two
 * in-memory ones). @Primary names the default, so OrderService needs no
 * @Qualifier. You met this error on purpose two days ago.
 */
@Repository
@Primary
public class JpaOrderRepository implements OrderRepository {

    private final OrderJpaRepository jpa;

    public JpaOrderRepository(OrderJpaRepository jpa) { this.jpa = jpa; }

    @Override public void save(Order order)            { jpa.save(order); }
    @Override public Optional<Order> findById(Long id) { return jpa.findById(id); }
    @Override public List<Order> findAll()             { return jpa.findAll(); }
}
