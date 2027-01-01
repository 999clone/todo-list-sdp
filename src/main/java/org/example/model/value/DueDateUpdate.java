package org.example.model.value;

import org.example.model.exception.ValidationException;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Immutable Value Object expressing the three unambiguous due-date edit intents in US 9:
 * keep the existing value, clear the due date, or set a new Gregorian date.
 */
public final class DueDateUpdate {
    public enum Kind {
        KEEP,
        CLEAR,
        SET
    }

    private static final DueDateUpdate KEEP_INSTANCE = new DueDateUpdate(Kind.KEEP, null);
    private static final DueDateUpdate CLEAR_INSTANCE = new DueDateUpdate(Kind.CLEAR, null);

    private final Kind kind;
    private final LocalDate date;

    private DueDateUpdate(Kind kind, LocalDate date) {
        this.kind = kind;
        this.date = date;
    }

    public static DueDateUpdate keep() {
        return KEEP_INSTANCE;
    }

    public static DueDateUpdate clear() {
        return CLEAR_INSTANCE;
    }

    public static DueDateUpdate set(LocalDate date) {
        if (date == null) {
            throw new ValidationException("برای ثبت مهلت جدید، تاریخ معتبر الزامی است.");
        }
        return new DueDateUpdate(Kind.SET, date);
    }

    public Kind getKind() {
        return kind;
    }

    public LocalDate getDate() {
        return date;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DueDateUpdate other)) return false;
        return kind == other.kind && Objects.equals(date, other.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kind, date);
    }
}
