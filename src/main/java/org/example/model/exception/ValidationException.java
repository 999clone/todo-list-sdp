package org.example.model.exception;

/**
 * Thrown when input values violate format, presence, length, or date constraints.
 */
public class ValidationException extends DomainException {
    public ValidationException(String message) {
        super(message);
    }
}
