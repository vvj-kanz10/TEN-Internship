package com.delivery;

/** The order cannot move to that status. */
public class InvalidStatusChangeException extends RuntimeException {
    public InvalidStatusChangeException(String message) {
        super(message);
    }
}
