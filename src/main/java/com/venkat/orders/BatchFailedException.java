package com.venkat.orders;

/**
 * A CHECKED exception — extends Exception, not RuntimeException.
 * Its whole purpose in this lab is experiment B. Note what you are forced to do
 * at every call site: declare it or catch it. That is what "checked" means.
 */
public class BatchFailedException extends Exception {
    public BatchFailedException(String message) { super(message); }
}
