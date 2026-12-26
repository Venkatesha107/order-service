package com.venkat.orders;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Service;

/**
 * TODO 2: make this a Spring bean too. Which annotation?
 */
@Service
public class PricingService {

    private static final BigDecimal UNIT_PRICE = new BigDecimal("118.00");

    public BigDecimal totalFor(int qty, CustomerType customerType) {
        BigDecimal gross    = UNIT_PRICE.multiply(BigDecimal.valueOf(qty));
        BigDecimal discount = gross.multiply(customerType.discountRate());
        return gross.subtract(discount).setScale(2, RoundingMode.HALF_UP);
    }
}
