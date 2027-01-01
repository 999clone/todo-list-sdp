package org.example.service;

import org.example.model.entity.Task;
import org.example.model.entity.TodoList;
import org.example.model.enums.Priority;
import org.example.model.enums.TaskStatus;
import org.example.model.exception.ResourceNotFoundException;
import org.example.model.exception.ValidationException;
import org.example.model.value.DueDateUpdate;
import org.example.model.value.OverdueTaskItem;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * Initial (v1) task management service covering US 7 to US 12.
 * Directly depends on InMemoryDataStore and LocalDate.now() (refactored in Stage 3).
 */
public class TaskService {
    private final InMemoryDataStore dataStore;

    public TaskService(InMemoryDataStore dataStore) {
        this.dataStore = dataStore;
    }

    public void ensureListAccessible(long ownerId, long listId) {
        requireOwnedList(ownerId, listId);
    }

    public Task addTask(long ownerId, long listId, String rawTitle, Priority priority, LocalDate dueDate) {
        requireOwnedList(ownerId, listId);
        String validatedTitle = Task.normalizeAndValidateTitle(rawTitle);
        if (priority == null) {
            throw new ValidationException("اولویت کار باید یکی از مقادیر کم، متوسط یا زیاد باشد.");
        }
        LocalDate today = LocalDate.now();
        if (dueDate != null) {
            Task.validateDueDate(dueDate, today);
        }
        Task task = new Task(
                dataStore.nextTaskId(),
                listId,
                ownerId,
                validatedTitle,
                priority,
                dueDate,
                today,
                LocalDateTime.now()
        );
        dataStore.tasks.put(task.getId(), task);
        return task;
    }

    public List<Task> getTasksInList(long ownerId, long listId) {
        requireOwnedList(ownerId, listId);
        return dataStore.tasks.values().stream()
                .filter(t -> t.isOwnedBy(ownerId) && t.getListId() == listId)
                .sorted(Comparator.comparingLong(Task::getId))
                .toList();
    }

    public Task getTaskDetails(long ownerId, long taskId) {
        return requireOwnedTask(ownerId, taskId);
    }

    public Task editTask(long ownerId, long taskId, String newRawTitle, Priority newPriority, DueDateUpdate dueDateUpdate) {
        Task task = requireOwnedTask(ownerId, taskId);
        task.updateDetails(newRawTitle, newPriority, dueDateUpdate, LocalDate.now());
        return task;
    }

    public Task changeTaskStatus(long ownerId, long taskId, TaskStatus targetStatus) {
        Task task = requireOwnedTask(ownerId, taskId);
        task.changeStatus(targetStatus);
        return task;
    }

    public boolean deleteTask(long ownerId, long taskId, boolean confirmed) {
        requireOwnedTask(ownerId, taskId);
        if (!confirmed) {
            return false;
        }
        dataStore.tasks.remove(taskId);
        return true;
    }

    public List<OverdueTaskItem> getOverdueTasks(long ownerId) {
        LocalDate today = LocalDate.now();
        return dataStore.tasks.values().stream()
                .filter(t -> t.isOwnedBy(ownerId) && t.isOverdue(today))
                .sorted(Comparator.comparing(Task::getDueDate).thenComparingLong(Task::getId))
                .map(task -> {
                    TodoList list = dataStore.lists.get(task.getListId());
                    return new OverdueTaskItem(
                            task.getId(),
                            task.getListId(),
                            list.getName(),
                            task.getTitle(),
                            task.getPriority(),
                            task.getDueDate(),
                            task.getStatus()
                    );
                })
                .toList();
    }

    private TodoList requireOwnedList(long ownerId, long listId) {
        TodoList list = dataStore.lists.get(listId);
        if (list == null || !list.isOwnedBy(ownerId)) {
            throw new ResourceNotFoundException();
        }
        return list;
    }

    private Task requireOwnedTask(long ownerId, long taskId) {
        Task task = dataStore.tasks.get(taskId);
        if (task == null || !task.isOwnedBy(ownerId)) {
            throw new ResourceNotFoundException();
        }
        return task;
    }
}
