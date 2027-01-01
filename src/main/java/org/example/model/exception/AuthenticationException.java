package org.example.model.exception;

/**
 * Thrown on invalid credentials or unauthenticated access to protected operations (US 4-12).
 */
public class AuthenticationException extends DomainException {
    public AuthenticationException(String message) {
        super(message);
    }
}
