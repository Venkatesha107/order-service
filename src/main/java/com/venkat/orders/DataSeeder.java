package com.venkat.orders;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Puts 20 orders, each with 3 lines, into the database at startup so the N+1 lab has
 * something to be slow about. 20 orders x 3 lines = 60 line rows.
 *
 * CommandLineRunner: Spring calls run() once, after the context is ready.
 *
 * Idempotent (Day 2, 9 Dec): with a real database that keeps its data, re-inserting
 * ids 1-20 on every start crashed the app with DataIntegrityViolationException.
 * H2 hid the bug because it started empty every time.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final OrderJpaRepository repository;

    public DataSeeder(OrderJpaRepository repository) { this.repository = repository; }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            System.out.println(">>> data already present, skipping seed");
            return;
        }
        for (long i = 1; i <= 20; i++) {
            Order order = new Order(i, "product-" + i, 3, new BigDecimal("354.00"));
            for (int k = 1; k <= 3; k++) {
                order.addLine(new OrderLine("sku-" + i + "-" + k, 1, new BigDecimal("118.00")));
            }
            repository.save(order);
        }
        System.out.println(">>> seeded 20 orders x 3 lines");
    }
}
