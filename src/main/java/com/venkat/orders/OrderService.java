package com.venkat.orders;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * TODO 3: annotate this class.
 *
 * TODO 4: write the constructor so Spring injects BOTH dependencies.
 *   - two parameters: OrderRepository and PricingService
 *   - assign them to the final fields
 *   - do NOT add @Autowired — a single constructor doesn't need it
 *
 * This is the same constructor you wrote by hand in OrderApp. The only
 * difference is WHO calls it.
 */
@Service
public class OrderService {

    private final OrderRepository repository;
    private final PricingService pricingService;

    // TODO 4: constructor here
    public OrderService(OrderRepository repository,PricingService pricingService){
        this.repository=repository;
        this.pricingService=pricingService;
    }

    //public record PlaceResult(Order order, boolean created) {}   // its own file, or nested in OrderService

public PlaceResult placeOrder(Long id, String productId, int qty, CustomerType type) {
    if (qty <= 0) throw new InvalidOrderException("quantity must be positive, got " + qty);
    if (productId == null || productId.isBlank()) throw new InvalidOrderException("productId is required");

    Optional<Order> existing = repository.findById(id);
    if (existing.isPresent()) {
        Order o = existing.get();
        boolean sameRequest = o.getProductId().equals(productId) && o.getQty() == qty;
        if (!sameRequest) {
            throw new OrderConflictException("order " + id + " already exists with different contents");
        }
        return new PlaceResult(o, false);                     // replay: no new work, no new price
    }

    BigDecimal total = pricingService.totalFor(qty, type);
    Order order = new Order(id, productId, qty, total);
    repository.save(order);
    return new PlaceResult(order, true);
}
    @Transactional
    public Order updateTotal(Long id, BigDecimal total) {
        Order order = repository.findById(id)
                .orElseThrow(() -> new InvalidOrderException("no order " + id));
        order.setTotal(total);
        repository.save(order);
        return order;
    }

    //public Optional<Order> findById(Long id) { return repository.findById(id); }
    public Optional<Order> findById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("id must be positive, got " + id);
        }
        return repository.findById(id);
    }
    public List<Order> findAll()             { return repository.findAll(); }
}
