package com.venkat.orders;

import java.math.BigDecimal;

public record OrderResponse(Long id, String productId, int qty, BigDecimal total,Integer version) {

    // Order is a JPA entity now, so these are getters. The JSON shape is unchanged.
    static OrderResponse from(Order order) {
        return new OrderResponse(order.getId(), order.getProductId(), order.getQty(), order.getTotal(), order.getVersion());
    }
}