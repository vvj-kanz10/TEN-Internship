package org.example.d7t2;

/** The request breaks a library rule (409). */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
