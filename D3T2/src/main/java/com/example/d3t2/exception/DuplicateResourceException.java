package com.example.d3t2.exception;

/** Thrown when the client tries to create something that already exists (becomes HTTP 409). */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
