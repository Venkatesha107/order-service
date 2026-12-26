package com.venkat.orders;

import jakarta.persistence.*;

import java.math.BigDecimal;

/**
 * The child side of a @OneToMany. One Order has many OrderLines.
 *
 * @GeneratedValue here, unlike Order, whose id the client supplies. IDENTITY means
 * the database assigns it (an auto-increment column) and Hibernate reads it back
 * after the insert.
 */
@Entity
@Table(name = "order_lines")
public class OrderLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String sku;
    private int qty;
    private BigDecimal lineTotal;

    /**
     * The OWNING side of the relationship: this is the table that holds the
     * foreign-key column. @OneToMany(mappedBy = "order") on the other side says
     * "the column lives over there, not here".
     *
     * ManyToOne defaults to EAGER - a trap of its own, and the opposite of the
     * OneToMany default. Set it LAZY explicitly, always.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    protected OrderLine() { }

    public OrderLine(String sku, int qty, BigDecimal lineTotal) {
        this.sku = sku;
        this.qty = qty;
        this.lineTotal = lineTotal;
    }

    public Long getId()          { return id; }
    public String getSku()       { return sku; }
    public int getQty()          { return qty; }
    public BigDecimal getLineTotal() { return lineTotal; }
    public Order getOrder()      { return order; }
    void setOrder(Order order)   { this.order = order; }
}
