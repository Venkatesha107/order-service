package com.venkat.orders;

/** Your exception. Note the cause-chaining constructor — weak-list item 20. */
public class InvalidOrderException extends RuntimeException {
    public InvalidOrderException(String message)                  { super(message); }
    public InvalidOrderException(String message, Throwable cause) { super(message, cause); }
}
