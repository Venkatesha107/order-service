package com.venkat.orders;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * ============================================================
 *  LAB — the persistence context, watched
 * ============================================================
 *
 * The question every experiment asks: after this method returns, has the row
 * in the ORDERS table changed?
 *
 * NOTE WHAT IS MISSING FROM ALL FOUR: there is no repository.save() anywhere.
 */
@Service
public class PersistenceContextService {

    private final OrderJpaRepository repository;

    public PersistenceContextService(OrderJpaRepository repository) {
        this.repository = repository;
    }

    // ------------------------------------------------------------------
    // A — dirty checking.
    //
    // PREDICT: does the row change? There is no save() call.
    // ------------------------------------------------------------------
    @Transactional
    public void bump(Long id, BigDecimal newTotal) {
        Order o = repository.findById(id).orElseThrow();
        o.setTotal(newTotal);
        // no save(). Nothing else. The method just ends.
    }

    // ------------------------------------------------------------------
    // B — identical, but NOT transactional.
    //
    // PREDICT first. Then explain the difference using one word.
    // ------------------------------------------------------------------
    public void bumpNoTransaction(Long id, BigDecimal newTotal) {
        Order o = repository.findById(id).orElseThrow();
        o.setTotal(newTotal);
    }

    // ------------------------------------------------------------------
    // C — the first-level cache.
    //
    // Two findById calls for the SAME id, in ONE transaction.
    // PREDICT: how many SELECT statements? And is first == second?
    // ------------------------------------------------------------------
    @Transactional(readOnly = true)
    public String readTwice(Long id) {
        Order first  = repository.findById(id).orElseThrow();
        Order second = repository.findById(id).orElseThrow();
        return "same object reference? " + (first == second);
    }

    // ------------------------------------------------------------------
    // D — readOnly = true, and a mutation anyway.
    //
    // PREDICT: does the row change? This is the one worth getting wrong.
    // ------------------------------------------------------------------
    @Transactional(readOnly = true)
    public void bumpReadOnly(Long id, BigDecimal newTotal) {
        Order o = repository.findById(id).orElseThrow();
        o.setTotal(newTotal);
    }
}
