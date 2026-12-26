package com.venkat.orders;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.function.Supplier;

/**
 * ============================================================
 *  LAB — N+1, counted
 * ============================================================
 *
 * Every endpoint loads the same 20 orders and sums their line totals.
 * The only difference is HOW the lines are fetched. The number that matters is
 * `sql statements`.
 *
 *   GET /np/a   lazy, one by one            -> expect 1 + 20 = 21
 *   GET /np/b   JOIN FETCH                  -> expect 1          (after TODO 1)
 *   GET /np/c   @EntityGraph                -> expect 1          (after TODO 2)
 *   GET /np/d   lazy, OUTSIDE a transaction -> expect an exception, not a number
 *
 * 20 orders is a lab. Picture 5,000.
 */
@RestController
@RequestMapping("/np")
public class NPlusOneController {

    private final OrderJpaRepository repository;
    private final QueryCounter counter;

    public NPlusOneController(OrderJpaRepository repository, QueryCounter counter) {
        this.repository = repository;
        this.counter = counter;
    }

    /**
     * A — the problem. @Transactional keeps the persistence context open, so the lazy
     * collection CAN be loaded when touched. One query for the orders, then one per
     * order when .getLines() wakes the proxy.
     */
    @GetMapping("/a")
    @Transactional(readOnly = true)
    public String lazy() {
        return measure("A  lazy (the N+1)", repository::findAll);
    }

    /**
     * B — fix one. Uncomment after TODO 1.
     */
    @GetMapping("/b")
    @Transactional(readOnly = true)
    public String joinFetch() {
         return measure("B  JOIN FETCH", repository::findAllWithLinesJoinFetch);
        //return "TODO 1 first: add findAllWithLinesJoinFetch() to OrderJpaRepository, then uncomment this line.";
    }

    /**
     * C — fix two. Uncomment after TODO 2.
     */
    @GetMapping("/c")
    @Transactional(readOnly = true)
    public String entityGraph() {
         return measure("C  @EntityGraph", repository::findAllBy);
        //return "TODO 2 first: add findAllBy() with @EntityGraph, then uncomment this line.";
    }

    /**
     * D — no @Transactional. The persistence context closes when findAll() returns,
     * so the lazy proxy has no session to load from.
     *
     * PREDICT what happens before you run it.
     */
    @GetMapping("/d")
    public String lazyNoTransaction() {
        return measure("D  lazy, NO transaction", repository::findAll);
    }

    // ---- harness ----
    private String measure(String label, Supplier<List<Order>> load) {
        long before = counter.count();
        String outcome;
        int lines = 0;
        try {
            List<Order> orders = load.get();
            for (Order o : orders) {
                lines += o.getLines().size();      // <-- this is what wakes the proxy
            }
            outcome = orders.size() + " orders, " + lines + " lines";
        } catch (Exception ex) {
            outcome = ex.getClass().getSimpleName() + ": " + ex.getMessage();
        }
        long after = counter.count();
        return label
                + "\n  sql statements : " + (after - before) + "   <-- the number that matters"
                + "\n  result         : " + outcome;
    }
}
