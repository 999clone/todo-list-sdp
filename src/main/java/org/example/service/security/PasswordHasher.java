package org.example.service.security;

/**
 * Abstraction for password hashing and verification (SRP, OCP, DIP).
 * Allows replacing SHA-256 with PBKDF2/BCrypt/Argon2 without changing {@code AuthService}.
 */
public interface PasswordHasher {

    /**
     * Hashes a validated raw password into a storable non-reversible string.
     *
     * @param rawPassword non-null raw password
     * @return encoded hash string (must not equal rawPassword)
     */
    String hash(String rawPassword);

    /**
     * Verifies whether a raw password matches a previously stored hash.
     *
     * @param rawPassword raw candidate password
     * @param storedHash  previously stored encoded hash
     * @return {@code true} if matching, {@code false} otherwise
     */
    boolean matches(String rawPassword, String storedHash);
}
