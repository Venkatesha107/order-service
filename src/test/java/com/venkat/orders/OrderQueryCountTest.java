package com.venkat.orders;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Locks in the N+1 fix.
 *
 * The resume claim is "cut 21 SQL statements to 1, locked in by a test asserting
 * the query count". This is that test. If someone removes `left join fetch o.lines`
 * from the repository, the first test goes red and the build fails.
 *
 * Why @Transactional: open-in-view is false, so without a transaction the lazy
 * `lines` collection would throw LazyInitializationException instead of issuing
 * queries. The transaction also rolls back after each test, so the seeded data
 * is untouched.
 *
 * Why em.clear(): the first-level cache (persistence context) would otherwise
 * serve the second load from memory and report zero queries.
 */
@SpringBootTest
@Transactional
class OrderQueryCountTest {

    @Autowired EntityManager em;
    @Autowired OrderJpaRepository repository;
    @Autowired QueryCounter counter;

    /** Runs the load with an empty persistence context, touches every lines
     *  collection so lazy proxies actually fire, and returns the SQL count. */
    private long queriesIssuedBy(Supplier<List<Order>> load) {
        em.clear();
        long before = counter.count();
        List<Order> orders = load.get();
        orders.forEach(o -> o.getLines().size());
        return counter.count() - before;
    }

    @Test
    void joinFetchLoadsOrdersAndLinesInOneQuery() {
        long queries = queriesIssuedBy(repository::findAllWithLinesJoinFetch);
        assertThat(queries)
            .as("JOIN FETCH must load orders and lines in a single statement")
            .isEqualTo(1);
    }

    @Test
    void entityGraphLoadsOrdersAndLinesInOneQuery() {
        long queries = queriesIssuedBy(repository::findAllBy);
        assertThat(queries)
            .as("@EntityGraph must load orders and lines in a single statement")
            .isEqualTo(1);
    }

    @Test
    void lazyLoadingIssuesMoreThanOneQuery() {
        // Proves the counter is alive. Without @BatchSize this would be 21 (1 + 20);
        // with @BatchSize(10) on 20 orders it is 3 (1 + 2 batches).
        long queries = queriesIssuedBy(repository::findAll);
        assertThat(queries)
            .as("plain findAll + touching lines must issue more than one statement")
            .isGreaterThan(1);
    }
}
