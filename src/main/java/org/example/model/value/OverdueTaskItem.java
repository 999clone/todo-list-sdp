package org.example.model.value;

import org.example.model.enums.Priority;
import org.example.model.enums.TaskStatus;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Immutable Value Object projecting an overdue task together with its owning list name (US 12).
 */
public final class OverdueTaskItem {
    private final long taskId;
    private final long listId;
    private final String listName;
    private final String title;
    private final Priority priority;
    private final LocalDate dueDate;
    private final TaskStatus status;

    public OverdueTaskItem(long taskId,
                           long listId,
                           String listName,
                           String title,
                           Priority priority,
                           LocalDate dueDate,
                           TaskStatus status) {
        this.taskId = taskId;
        this.listId = listId;
        this.listName = Objects.requireNonNull(listName, "listName must not be null");
        this.title = Objects.requireNonNull(title, "title must not be null");
        this.priority = Objects.requireNonNull(priority, "priority must not be null");
        this.dueDate = Objects.requireNonNull(dueDate, "dueDate must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
    }

    public long getTaskId() {
        return taskId;
    }

    public long getListId() {
        return listId;
    }

    public String getListName() {
        return listName;
    }

    public String getTitle() {
        return title;
    }

    public Priority getPriority() {
        return priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public TaskStatus getStatus() {
        return status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OverdueTaskItem other)) return false;
        return taskId == other.taskId
                && listId == other.listId
                && listName.equals(other.listName)
                && title.equals(other.title)
                && priority == other.priority
                && dueDate.equals(other.dueDate)
                && status == other.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(taskId, listId, listName, title, priority, dueDate, status);
    }
}
