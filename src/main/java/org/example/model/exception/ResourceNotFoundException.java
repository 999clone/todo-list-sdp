package org.example.model.exception;

/**
 * Thrown when a requested list or task does not exist or belongs to another user.
 * Uses the unified message mandated by the specification to prevent leaking ownership.
 */
public class ResourceNotFoundException extends DomainException {
    public static final String NOT_FOUND_MESSAGE = "مورد یافت نشد";

    public ResourceNotFoundException() {
        super(NOT_FOUND_MESSAGE);
    }

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
