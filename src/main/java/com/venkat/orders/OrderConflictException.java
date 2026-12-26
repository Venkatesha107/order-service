package com.venkat.orders;

/** Your exception. Note the cause-chaining constructor — weak-list item 20. */
public class OrderConflictException extends RuntimeException {
    public OrderConflictException(String message)                  { super(message); }
    public OrderConflictException(String message, Throwable cause) { super(message, cause); }
}
