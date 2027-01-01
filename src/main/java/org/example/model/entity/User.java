package org.example.model.entity;

import org.example.model.exception.ValidationException;
import org.example.model.value.Username;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Domain Entity representing a registered user account (US 1, US 2, US 3).
 * Raw passwords are never stored; only the hashed representation is held.
 */
public class User {
    private final long id;
    private final Username username;
    private final String passwordHash;
    private final LocalDateTime createdAt;

    public User(long id, Username username, String passwordHash, LocalDateTime createdAt) {
        if (id <= 0) {
            throw new ValidationException("شناسه کاربر باید عددی مثبت باشد.");
        }
        if (username == null) {
            throw new ValidationException("نام کاربری الزامی است.");
        }
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new ValidationException("هش رمز عبور نامعتبر است.");
        }
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
    }

    public long getId() {
        return id;
    }

    public Username getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Creates a detached copy for repository snapshot isolation.
     */
    public User copy() {
        return new User(id, username, passwordHash, createdAt);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User other)) return false;
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "'}";
    }
}
