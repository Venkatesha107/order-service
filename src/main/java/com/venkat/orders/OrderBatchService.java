package com.venkat.orders;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * ============================================================
 *  LAB — @Transactional, watched rather than described
 * ============================================================
 *
 * Every method here saves ONE order, then fails. The question each time is the
 * same: after the failure, how many rows are in the ORDERS table?
 *
 *    1 row  = no transaction. The save was already permanent.
 *    0 rows = the transaction rolled back.
 *
 * Three experiments, three different answers, and two of them are surprises.
 * Run each BEFORE and AFTER you change anything.
 */
@Service
public class OrderBatchService {

    private final OrderRepository repository;
    private final PricingService pricing;

    public OrderBatchService(OrderRepository repository, PricingService pricing) {
        this.repository = repository;
        this.pricing = pricing;
    }

    private Order build(Long id) {
        BigDecimal total = pricing.totalFor(1, CustomerType.REGULAR);
        return new Order(id, "lab-item", 1, total);
    }

    // ------------------------------------------------------------------
    // EXPERIMENT A — does rollback actually happen?
    //
    // TODO A1: run it as it is. One save, then an UNCHECKED exception.
    //          Count the rows. Write the number down.
    // TODO A2: add @Transactional to this method. Restart. Run it again.
    //          Count again. Explain the difference in one sentence.
    // ------------------------------------------------------------------
    @Transactional
    public void saveThenFailUnchecked(Long id) {
        repository.save(build(id));
        throw new InvalidOrderException("deliberate failure AFTER the save (unchecked)");
    }

    // ------------------------------------------------------------------
    // EXPERIMENT B — the one that catches people out.
    //
    // Identical to A, except the exception is CHECKED.
    //
    // TODO B1: add @Transactional to this method too. Restart. Run it.
    // TODO B2: PREDICT the row count first. It is not what you expect.
    //          Then make it roll back. The fix is one attribute on the
    //          annotation - find it before you look it up.
    // ------------------------------------------------------------------
    @Transactional (rollbackFor = Exception.class)
    public void saveThenFailChecked(Long id) throws BatchFailedException {
        repository.save(build(id));
        throw new BatchFailedException("deliberate failure AFTER the save (checked)");
    }

    // ------------------------------------------------------------------
    // EXPERIMENT C — self-invocation.
    //
    // This method has NO @Transactional. It calls one that does.
    //
    // TODO C1: with @Transactional already on saveThenFailUnchecked (from A2),
    //          run this. PREDICT the row count first.
    // TODO C2: explain the result using the two-objects diagram.
    //          What is `this`, and what is it NOT?
    // TODO C3: name two ways to fix it. One is a design change, one is a hack.
    //          Say which you would defend in a code review.
    // ------------------------------------------------------------------
    public void viaSelfCall(Long id) {
        this.saveThenFailUnchecked(id);
    }
}
