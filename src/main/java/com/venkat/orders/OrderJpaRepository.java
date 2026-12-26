package com.venkat.orders;

import org.hibernate.annotations.BatchSize;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import org.springframework.data.domain.Pageable;
import java.util.List;

/**
 * Spring Data writes the implementation at startup. You add query methods either by
 * NAMING them (findByProductId) or by writing JPQL with @Query.
 *
 * ------------------------------------------------------------------
 * TODO 1 - FIX ONE: JOIN FETCH
 *   Add a method that loads every Order AND its lines in ONE query.
 *
 *     @Query("select distinct o from Order o left join fetch o.lines")
 *     List<Order> findAllWithLinesJoinFetch();
 *
 *   Two things to work out before you run it:
 *     - why LEFT join rather than a plain join?
 *     - why `distinct`? (hint: one order with 3 lines produces 3 rows)
 *
 * TODO 2 - FIX TWO: @EntityGraph
 *   Same result, declarative instead of JPQL:
 *
 *     @EntityGraph(attributePaths = "lines")
 *     List<Order> findAllBy();
 *
 *   `findAllBy` is not a typo - Spring Data needs a derived-query name to attach
 *   the graph to. Import org.springframework.data.jpa.repository.EntityGraph.
 *
 * TODO 3 - FIX THREE: @BatchSize  (do this one LAST)
 *   Put @BatchSize(size = 10) on the `lines` collection in Order.
 *   Then re-run endpoint A and watch ITS number change too. Explain why.
 * ------------------------------------------------------------------
 */
public interface OrderJpaRepository extends JpaRepository<Order, Long> {

    @Query("select distinct o from Order o left join fetch o.lines")
      List<Order> findAllWithLinesJoinFetch();

    @EntityGraph(attributePaths = "lines")
      List<Order> findAllBy();

    //Page<Order> findAll(Pageable pageable);   // already inherited — just use it

    @Query(value = "select distinct o from Order o left join fetch o.lines",
            countQuery = "select count(o) from Order o")
    Page<Order> findAllWithLines(Pageable pageable);
}
