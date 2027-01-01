package org.example.model.value;

import org.example.model.exception.ValidationException;

import java.util.Locale;
import java.util.Objects;

/**
 * Immutable Value Object representing a trimmed, non-blank username.
 * Equality and canonical key ignore letter case to prevent look-alike duplicates.
 */
public final class Username {
    private final String value;
    private final String canonical;

    public Username(String rawValue) {
        if (rawValue == null) {
            throw new ValidationException("نام کاربری الزامی است.");
        }
        String trimmed = rawValue.trim();
        if (trimmed.isEmpty()) {
            throw new ValidationException("نام کاربری الزامی است و نمی‌تواند خالی باشد.");
        }
        this.value = trimmed;
        this.canonical = trimmed.toLowerCase(Locale.ROOT);
    }

    public String getValue() {
        return value;
    }

    public String getCanonical() {
        return canonical;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Username other)) return false;
        return canonical.equals(other.canonical);
    }

    @Override
    public int hashCode() {
        return Objects.hash(canonical);
    }

    @Override
    public String toString() {
        return value;
    }
}
