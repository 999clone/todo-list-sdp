package org.example.model.entity;

import org.example.model.enums.Priority;
import org.example.model.enums.TaskStatus;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.ValidationException;
import org.example.model.value.DueDateUpdate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Domain Entity representing a single task inside a {@link TodoList} (US 7 to US 12).
 * Enforces title length, priority presence, due-date validity, editability, atomic updates,
 * and strict status transition rules.
 */
public class Task {
    public static final int MIN_TITLE_LENGTH = 1;
    public static final int MAX_TITLE_LENGTH = 80;

    private final long id;
    private final long listId;
    private final long ownerId;
    private String title;
    private Priority priority;
    private LocalDate dueDate;
    private TaskStatus status;
    private final LocalDateTime createdAt;

    public Task(long id,
                long listId,
                long ownerId,
                String rawTitle,
                Priority priority,
                LocalDate dueDate,
                LocalDate today,
                LocalDateTime createdAt) {
        this(id, listId, ownerId, rawTitle, priority, dueDate, TaskStatus.NOT_DONE, createdAt, true, today);
    }

    private Task(long id,
                 long listId,
                 long ownerId,
                 String rawTitle,
                 Priority priority,
                 LocalDate dueDate,
                 TaskStatus status,
                 LocalDateTime createdAt,
                 boolean validateDueDateAgainstToday,
                 LocalDate today) {
        if (id <= 0) {
            throw new ValidationException("شناسه کار باید عددی مثبت باشد.");
        }
        if (listId <= 0) {
            throw new ValidationException("شناسه فهرست باید عددی مثبت باشد.");
        }
        if (ownerId <= 0) {
            throw new ValidationException("شناسه مالک کار باید عددی مثبت باشد.");
        }
        String validatedTitle = normalizeAndValidateTitle(rawTitle);
        if (priority == null) {
            throw new ValidationException("اولویت کار باید یکی از مقادیر کم، متوسط یا زیاد باشد.");
        }
        if (validateDueDateAgainstToday && dueDate != null) {
            validateDueDate(dueDate, today);
        }
        if (status == null) {
            throw new ValidationException("وضعیت کار الزامی است.");
        }

        this.id = id;
        this.listId = listId;
        this.ownerId = ownerId;
        this.title = validatedTitle;
        this.priority = priority;
        this.dueDate = dueDate;
        this.status = status;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
    }

    /**
     * Reconstructs an existing task (e.g., repository snapshot or seed) without re-checking historical due dates.
     */
    public static Task restore(long id,
                               long listId,
                               long ownerId,
                               String rawTitle,
                               Priority priority,
                               LocalDate dueDate,
                               TaskStatus status,
                               LocalDateTime createdAt) {
        return new Task(id, listId, ownerId, rawTitle, priority, dueDate, status, createdAt, false, null);
    }

    /**
     * Trims the task title and enforces the 1..80 character rule (US 7 & US 9).
     */
    public static String normalizeAndValidateTitle(String rawTitle) {
        if (rawTitle == null) {
            throw new ValidationException("عنوان کار الزامی است.");
        }
        String trimmed = rawTitle.trim();
        int charCount = trimmed.codePointCount(0, trimmed.length());
        if (charCount < MIN_TITLE_LENGTH || charCount > MAX_TITLE_LENGTH) {
            throw new ValidationException(
                    "عنوان کار پس از حذف فاصله‌های ابتدا و انتها باید بین ۱ تا ۸۰ نویسه باشد."
            );
        }
        return trimmed;
    }

    /**
     * Validates that a provided due date is today or in the future (US 7 & US 9).
     */
    public static void validateDueDate(LocalDate dueDate, LocalDate today) {
        Objects.requireNonNull(today, "today must not be null");
        if (dueDate.isBefore(today)) {
            throw new ValidationException("مهلت کار باید یک تاریخ معتبر میلادی از امروز به بعد باشد.");
        }
    }

    public long getId() {
        return id;
    }

    public long getListId() {
        return listId;
    }

    public long getOwnerId() {
        return ownerId;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isOwnedBy(long userId) {
        return this.ownerId == userId;
    }

    public boolean isEditable() {
        return this.status == TaskStatus.NOT_DONE;
    }

    public boolean isOverdue(LocalDate today) {
        Objects.requireNonNull(today, "today must not be null");
        return this.status == TaskStatus.NOT_DONE
                && this.dueDate != null
                && this.dueDate.isBefore(today);
    }

    /**
     * Atomically updates title, priority, and/or due date (US 9).
     * All validations run before mutating any field so invalid updates leave state untouched.
     */
    public void updateDetails(String newRawTitle,
                              Priority newPriority,
                              DueDateUpdate dueDateUpdate,
                              LocalDate today) {
        if (!isEditable()) {
            throw new BusinessRuleException("فقط کارهای انجام‌نشده قابل ویرایش هستند.");
        }
        String validatedTitle = newRawTitle != null ? normalizeAndValidateTitle(newRawTitle) : this.title;
        Priority validatedPriority = newPriority != null ? newPriority : this.priority;

        DueDateUpdate update = dueDateUpdate != null ? dueDateUpdate : DueDateUpdate.keep();
        LocalDate nextDueDate = this.dueDate;
        switch (update.getKind()) {
            case KEEP -> nextDueDate = this.dueDate;
            case CLEAR -> nextDueDate = null;
            case SET -> {
                validateDueDate(update.getDate(), today);
                nextDueDate = update.getDate();
            }
        }

        // Commit all mutations only after every check succeeds (all-or-nothing atomicity).
        this.title = validatedTitle;
        this.priority = validatedPriority;
        this.dueDate = nextDueDate;
    }

    /**
     * Changes task status (US 10). Rejects transitioning to the already active status.
     */
    public void changeStatus(TaskStatus targetStatus) {
        if (targetStatus == null) {
            throw new ValidationException("وضعیت جدید کار نامعتبر است.");
        }
        if (this.status == targetStatus) {
            throw new BusinessRuleException("وضعیت فعلی کار همین مقدار است و تغییری ثبت نشد.");
        }
        this.status = targetStatus;
    }

    /**
     * Creates a detached copy for repository snapshot isolation.
     */
    public Task copy() {
        return Task.restore(id, listId, ownerId, title, priority, dueDate, status, createdAt);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Task other)) return false;
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Task{id=" + id + ", listId=" + listId + ", title='" + title
                + "', priority=" + priority + ", dueDate=" + dueDate + ", status=" + status + '}';
    }
}
