package com.venkat.orders;

import java.math.BigDecimal;

/** Your enum-with-rate from SolidLearning — the Open/Closed fix. Unchanged. */
public enum CustomerType {

    REGULAR (new BigDecimal("0.00")),
    PREMIUM (new BigDecimal("0.10")),
    PARTNER (new BigDecimal("0.20")),
    STUDENT (new BigDecimal("0.15"));

    private final BigDecimal discountRate;

    CustomerType(BigDecimal discountRate) { this.discountRate = discountRate; }

    public BigDecimal discountRate() { return discountRate; }
}
