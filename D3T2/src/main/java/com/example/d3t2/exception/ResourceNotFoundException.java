package com.example.d3t2.exception;

/** Thrown when something the client asked for does not exist (becomes HTTP 404). */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
