package com.venkat.orders;

public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(Long id) { super("no order " + id); }
}
