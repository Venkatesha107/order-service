package com.venkat.orders;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.BatchSize;

/**
 * JPA entity, not a record: JPA constructs the instance before it has the data and
 * mutates fields on loaded objects. Records are excellent DTOs and terrible entities.
 *
 * @Table(name = "orders") because ORDER is a reserved SQL word.
 */
@Entity
@Table(name = "orders")
public class Order {

    @Id
    private Long id;

    private String productId;
    private int qty;
    private BigDecimal total;

    /**
     * ============================================================
     *  Optimistic locking.
     * ============================================================
     *
     * Hibernate manages this column. You never set it.
     *
     * Every UPDATE it generates becomes:
     *     update orders set total=?, version=?  where id=? AND version=?
     *                                   ^new                     ^the one you loaded
     *
     * If somebody else committed in between, their commit already bumped the
     * column, so this UPDATE matches ZERO rows. Hibernate checks the rows-affected
     * count, sees 0, and throws instead of silently losing your write.
     *
     * That is COMPARE-AND-SWAP, with a row instead of a memory address:
     *     read the value -> write only if it has not moved -> otherwise retry.
     */
    @Version
    private Integer version;

    /**
     * ============================================================
     *  The relationship the N+1 lab is built on.
     * ============================================================
     *
     * @OneToMany defaults to LAZY - Hibernate puts a PROXY here, not a List, and
     * runs `select * from order_lines where order_id = ?` only when something
     * actually touches it. One extra query PER ORDER. That is the N+1 problem.
     *
     * cascade = ALL          : saving an Order saves its lines too
     * orphanRemoval = true   : removing a line from this list deletes the row
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size=10)
    private List<OrderLine> lines = new ArrayList<>();

    protected Order() { }

    public Order(Long id, String productId, int qty, BigDecimal total) {
        this.id = id;
        this.productId = productId;
        this.qty = qty;
        this.total = total;
    }

    /** Keeps BOTH sides of the relationship consistent. Forgetting the back-reference
     *  is the classic bug: the row saves with a null order_id. */
    public void addLine(OrderLine line) {
        lines.add(line);
        line.setOrder(this);
    }

    public Long getId()             { return id; }
    public Integer getVersion()     { return version; }
    public String getProductId()    { return productId; }
    public int getQty()             { return qty; }
    public BigDecimal getTotal()    { return total; }
    public List<OrderLine> getLines() { return lines; }

    public void setTotal(BigDecimal total) { this.total = total; }

    @Override
    public String toString() {
        return "Order[id=" + id + ", productId=" + productId + ", qty=" + qty + "]";
    }
}
