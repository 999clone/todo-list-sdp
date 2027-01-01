package org.example.model.value;

import org.example.model.exception.ValidationException;

import java.util.Objects;

/**
 * Immutable Value Object representing a list row in US 5 (id, name, remaining NOT_DONE count).
 */
public final class TodoListSummary {
    private final long listId;
    private final String name;
    private final int pendingTaskCount;

    public TodoListSummary(long listId, String name, int pendingTaskCount) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("نام فهرست در خلاصه نباید خالی باشد.");
        }
        if (pendingTaskCount < 0) {
            throw new ValidationException("تعداد کارهای انجام‌نشده نمی‌تواند منفی باشد.");
        }
        this.listId = listId;
        this.name = name;
        this.pendingTaskCount = pendingTaskCount;
    }

    public long getListId() {
        return listId;
    }

    public String getName() {
        return name;
    }

    public int getPendingTaskCount() {
        return pendingTaskCount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TodoListSummary other)) return false;
        return listId == other.listId
                && pendingTaskCount == other.pendingTaskCount
                && name.equals(other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(listId, name, pendingTaskCount);
    }
}
