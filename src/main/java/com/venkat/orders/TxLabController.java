package com.venkat.orders;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Lab harness. Each endpoint counts the rows, runs one experiment, swallows the
 * expected failure, counts again, and reports. Hit them in a browser.
 *
 *   GET /tx/whoami   - is OrderBatchService proxied right now?
 *   GET /tx/a/{id}   - unchecked exception after a save
 *   GET /tx/b/{id}   - CHECKED exception after a save
 *   GET /tx/c/{id}   - self-invocation
 *
 * Use a FRESH id each run (the ORDERS table keeps whatever survived).
 */
@RestController
@RequestMapping("/tx")
public class TxLabController {

    private final OrderBatchService batch;
    private final OrderRepository repository;

    public TxLabController(OrderBatchService batch, OrderRepository repository) {
        this.batch = batch;
        this.repository = repository;
    }

    @GetMapping("/whoami")
    public String whoami() {
        return "OrderBatchService bean class = " + batch.getClass().getName();
    }

    @GetMapping("/a/{id}")
    public String a(@PathVariable Long id) {
        return run("A  unchecked exception", () -> batch.saveThenFailUnchecked(id));
    }

    @GetMapping("/b/{id}")
    public String b(@PathVariable Long id) {
        return run("B  CHECKED exception", () -> batch.saveThenFailChecked(id));
    }

    @GetMapping("/c/{id}")
    public String c(@PathVariable Long id) {
        return run("C  self-invocation", () -> batch.viaSelfCall(id));
    }

    // ---- harness ----
    @FunctionalInterface interface Experiment { void run() throws Exception; }

    private String run(String label, Experiment e) {
        String threadAtStart = Thread.currentThread().getName();
        long before = repository.findAll().size();
        String outcome;
        try {
            e.run();
            outcome = "no exception (unexpected)";
        } catch (Exception ex) {
            outcome = ex.getClass().getSimpleName() + ": " + ex.getMessage();
        }
        long after = repository.findAll().size();
        return label
                + "\n  rows before : " + before
                + "\n  rows after  : " + after
                + "\n  delta       : " + (after - before) + "   <-- 0 means ROLLED BACK, 1 means COMMITTED"
                + "\n  threw       : " + outcome
                + "\n  bean class  : " + batch.getClass().getSimpleName()
                + "\n  thread      : " + threadAtStart
                + " -> " + Thread.currentThread().getName()
                + "   <-- ONE thread, annotation or not";
    }
}
