package com.phoneshop.backend.exception;

/**
 * Thrown when a requested resource does not exist. Mapped to {@code 404 Not Found}
 * by {@link GlobalExceptionHandler}.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    /** Builds the message {@code "<resource> with id <id> not found"}. */
    public ResourceNotFoundException(String resource, Object id) {
        this(resource + " with id " + id + " not found");
    }
}
