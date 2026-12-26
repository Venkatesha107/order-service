package com.venkat.orders;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.function.Consumer;

/**
 * Harness. Reads the row BEFORE, runs one experiment, reads the row AFTER (in a
 * fresh read, outside the experiment's transaction), and reports both totals plus
 * the SQL statement count.
 *
 *   GET /pc/a/{id}   @Transactional + setTotal, no save()
 *   GET /pc/b/{id}   same, NO transaction
 *   GET /pc/c/{id}   two findById in one transaction
 *   GET /pc/d/{id}   @Transactional(readOnly = true) + setTotal
 *
 * Use ids 1..20 (seeded). Their total starts at 354.00.
 */
@RestController
@RequestMapping("/pc")
public class PersistenceContextController {

    private static final BigDecimal NEW_TOTAL = new BigDecimal("999.00");

    private final PersistenceContextService service;
    private final OrderJpaRepository repository;
    private final QueryCounter counter;

    public PersistenceContextController(PersistenceContextService service,
                                        OrderJpaRepository repository,
                                        QueryCounter counter) {
        this.service = service;
        this.repository = repository;
        this.counter = counter;
    }

    @GetMapping("/a/{id}")
    public String a(@PathVariable Long id) {
        return run("A  @Transactional + setTotal, NO save()", id,
                   x -> service.bump(x, NEW_TOTAL));
    }

    @GetMapping("/b/{id}")
    public String b(@PathVariable Long id) {
        return run("B  same, NO transaction", id,
                   x -> service.bumpNoTransaction(x, NEW_TOTAL));
    }

    @GetMapping("/c/{id}")
    public String c(@PathVariable Long id) {
        long before = counter.count();
        String note;
        try { note = service.readTwice(id); }
        catch (Exception ex) { note = ex.getClass().getSimpleName() + ": " + ex.getMessage(); }
        long after = counter.count();
        return "C  two findById in ONE transaction"
                + "\n  sql statements : " + (after - before) + "   <-- how many SELECTs?"
                + "\n  " + note;
    }

    @GetMapping("/d/{id}")
    public String d(@PathVariable Long id) {
        return run("D  @Transactional(readOnly = true) + setTotal", id,
                   x -> service.bumpReadOnly(x, NEW_TOTAL));
    }

    // ---- harness ----
    private String run(String label, Long id, Consumer<Long> experiment) {
        BigDecimal before = totalOf(id);
        long sqlBefore = counter.count();
        String outcome;
        try {
            experiment.accept(id);
            outcome = "no exception";
        } catch (Exception ex) {
            outcome = ex.getClass().getSimpleName() + ": " + ex.getMessage();
        }
        long sqlAfter = counter.count();
        BigDecimal after = totalOf(id);
        return label
                + "\n  total before   : " + before
                + "\n  total after    : " + after
                + "\n  changed?       : " + (before.compareTo(after) != 0 ? "YES - the row was UPDATED" : "no")
                + "\n  sql statements : " + (sqlAfter - sqlBefore)
                + "\n  threw          : " + outcome;
    }

    private BigDecimal totalOf(Long id) {
        return repository.findById(id).map(Order::getTotal).orElse(null);
    }
}
