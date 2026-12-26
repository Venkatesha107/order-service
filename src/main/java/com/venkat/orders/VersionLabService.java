package com.venkat.orders;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * ============================================================
 *  LAB — optimistic locking, as a deterministic race
 * ============================================================
 *
 * A real race needs two users at the same instant, which is hard to reproduce.
 * This reproduces the SAME SITUATION deterministically, using something you
 * measured yesterday: an entity loaded in one transaction is DETACHED once that
 * transaction ends, and it carries the version it was loaded with.
 *
 * So two detached copies = two users who both loaded the page before either saved.
 */
@Service
public class VersionLabService {

    private final OrderJpaRepository repository;
    private final EntityManager em;

    public VersionLabService(OrderJpaRepository repository, EntityManager em) {
        this.repository = repository;
        this.em = em;
    }

    /** Each call is its own transaction, so what comes back is DETACHED - a snapshot
     *  of the row as that "user" saw it, version included. */
    @Transactional(readOnly = true, propagation = Propagation.REQUIRES_NEW)
    public Order loadAsUser(Long id) {
        return repository.findById(id).orElseThrow();
    }

    /** Writes a detached copy back. save() on a detached entity is a MERGE:
     *  Hibernate copies its state onto a managed instance and flushes - and the
     *  UPDATE carries `where version = <the version this copy was loaded with>`. */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveAsUser(Order detached, BigDecimal newTotal) {
        detached.setTotal(newTotal);
        repository.save(detached);
        em.flush();                 // force the UPDATE now, so the failure surfaces here
    }

    // ------------------------------------------------------------------
    // PESSIMISTIC - the other strategy.
    //
    // SELECT ... FOR UPDATE. The row is LOCKED for the whole transaction;
    // anyone else asking for it waits. No conflict is possible, because no
    // second reader ever gets a stale copy.
    // ------------------------------------------------------------------
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public String bumpPessimistic(Long id, BigDecimal newTotal) {
        Order o = em.find(Order.class, id, LockModeType.PESSIMISTIC_WRITE);
        o.setTotal(newTotal);
        return "locked, updated, released at commit";
    }
}
