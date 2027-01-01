package org.example.model.entity;

import org.example.model.exception.ValidationException;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Domain Entity representing a user-owned task list (US 4, US 5, US 6).
 */
public class TodoList {
    public static final int MIN_NAME_LENGTH = 1;
    public static final int MAX_NAME_LENGTH = 40;

    private final long id;
    private final long ownerId;
    private String name;
    private final LocalDateTime createdAt;

    public TodoList(long id, long ownerId, String rawName, LocalDateTime createdAt) {
        if (id <= 0) {
            throw new ValidationException("شناسه فهرست باید عددی مثبت باشد.");
        }
        if (ownerId <= 0) {
            throw new ValidationException("شناسه مالک فهرست باید عددی مثبت باشد.");
        }
        this.id = id;
        this.ownerId = ownerId;
        this.name = normalizeAndValidateName(rawName);
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
    }

    /**
     * Trims the list name and enforces the 1..40 character rule (US 4).
     */
    public static String normalizeAndValidateName(String rawName) {
        if (rawName == null) {
            throw new ValidationException("نام فهرست الزامی است.");
        }
        String trimmed = rawName.trim();
        int charCount = trimmed.codePointCount(0, trimmed.length());
        if (charCount < MIN_NAME_LENGTH || charCount > MAX_NAME_LENGTH) {
            throw new ValidationException(
                    "نام فهرست پس از حذف فاصله‌های ابتدا و انتها باید بین ۱ تا ۴۰ نویسه باشد."
            );
        }
        return trimmed;
    }

    public long getId() {
        return id;
    }

    public long getOwnerId() {
        return ownerId;
    }

    public String getName() {
        return name;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isOwnedBy(long userId) {
        return this.ownerId == userId;
    }

    public void rename(String rawNewName) {
        this.name = normalizeAndValidateName(rawNewName);
    }

    /**
     * Creates a detached copy for repository snapshot isolation.
     */
    public TodoList copy() {
        return new TodoList(id, ownerId, name, createdAt);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TodoList other)) return false;
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "TodoList{id=" + id + ", ownerId=" + ownerId + ", name='" + name + "'}";
    }
}
