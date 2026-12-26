package com.venkat.orders;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Request body for PUT /orders/{id}.
 *
 * `version` is the whole point: the client echoes back the version it was handed
 * in the last OrderResponse. Without it the server loads a fresh entity, the
 * versions match, and @Version protects nothing.
 *
 * This is HTTP's If-Match, carried in the body instead of a header.
 */
public record UpdateOrderRequest(
        @NotNull @Positive BigDecimal total,
        @NotNull Integer version) {
}