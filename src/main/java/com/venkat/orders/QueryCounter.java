package com.venkat.orders;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.stereotype.Component;

/**
 * Reads Hibernate's own counter of SQL statements prepared since startup.
 * Needs hibernate.generate_statistics=true in application.properties.
 *
 * This is how you MEASURE an N+1 instead of guessing. The same Statistics object
 * is available in production via Actuator, and counting queries per request is a
 * standard way to catch this class of bug before a customer does.
 */
@Component
public class QueryCounter {

    private final Statistics stats;

    public QueryCounter(EntityManagerFactory emf) {
        this.stats = emf.unwrap(SessionFactory.class).getStatistics();
    }

    public long count() { return stats.getPrepareStatementCount(); }
}
