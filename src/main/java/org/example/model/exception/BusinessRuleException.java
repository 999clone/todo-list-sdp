package org.example.model.exception;

/**
 * Thrown when an operation violates a business invariant or state rule.
 */
public class BusinessRuleException extends DomainException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
