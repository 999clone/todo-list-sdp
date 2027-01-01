package org.example.service;

import org.example.model.entity.Task;
import org.example.model.entity.TodoList;
import org.example.model.enums.Priority;
import org.example.model.enums.TaskStatus;
import org.example.model.exception.ResourceNotFoundException;
import org.example.model.exception.ValidationException;
import org.example.model.value.DueDateUpdate;
import org.example.model.value.OverdueTaskItem;
import org.example.repository.TaskRepository;
import org.example.repository.TodoListRepository;
import org.example.service.sorting.TaskSortStrategy;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Application service coordinating task operations across lists (US 7 to US 12).
 *
 * <p>Receives {@link TaskRepository}, {@link TodoListRepository}, {@link TaskSortStrategy},
 * and {@link Clock} via constructor injection (DIP &amp; OCP).
 */
public class TaskService {
    private final TaskRepository taskRepository;
    private final TodoListRepository listRepository;
    private final TaskSortStrategy overdueSortStrategy;
    private final Clock clock;

    public TaskService(TaskRepository taskRepository,
                       TodoListRepository listRepository,
                       TaskSortStrategy overdueSortStrategy,
                       Clock clock) {
        this.taskRepository = Objects.requireNonNull(taskRepository, "taskRepository must not be null");
        this.listRepository = Objects.requireNonNull(listRepository, "listRepository must not be null");
        this.overdueSortStrategy = Objects.requireNonNull(overdueSortStrategy, "overdueSortStrategy must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    /**
     * Verifies that the target list exists and belongs to the user before collecting task fields (US 7).
     */
    public void ensureListAccessible(long ownerId, long listId) {
        requireOwnedList(ownerId, listId);
    }

    /**
     * Adds a new task in {@code NOT_DONE} status to an owned list (US 7).
     * All validations run before requesting {@code nextId()} so rejected operations consume no id.
     */
    public Task addTask(long ownerId,
                        long listId,
                        String rawTitle,
                        Priority priority,
                        LocalDate dueDate) {
        requireOwnedList(ownerId, listId);
        String validatedTitle = Task.normalizeAndValidateTitle(rawTitle);
        if (priority == null) {
            throw new ValidationException("اولویت کار باید یکی از مقادیر کم، متوسط یا زیاد باشد.");
        }
        LocalDate today = LocalDate.now(clock);
        if (dueDate != null) {
            Task.validateDueDate(dueDate, today);
        }
        Task newTask = new Task(
                taskRepository.nextId(),
                listId,
                ownerId,
                validatedTitle,
                priority,
                dueDate,
                today,
                LocalDateTime.now(clock)
        );
        return taskRepository.save(newTask);
    }

    /**
     * Returns all tasks inside an owned list ordered by ascending task identifier (US 8).
     */
    public List<Task> getTasksInList(long ownerId, long listId) {
        requireOwnedList(ownerId, listId);
        return taskRepository.findByListIdAndOwnerId(listId, ownerId);
    }

    /**
     * Fetches a single task owned by the user or throws unified {@code مورد یافت نشد}.
     */
    public Task getTaskDetails(long ownerId, long taskId) {
        return requireOwnedTask(ownerId, taskId);
    }

    /**
     * Atomically updates a {@code NOT_DONE} task's title, priority, and/or due date (US 9).
     */
    public Task editTask(long ownerId,
                         long taskId,
                         String newRawTitle,
                         Priority newPriority,
                         DueDateUpdate dueDateUpdate) {
        Task task = requireOwnedTask(ownerId, taskId);
        task.updateDetails(newRawTitle, newPriority, dueDateUpdate, LocalDate.now(clock));
        return taskRepository.save(task);
    }

    /**
     * Transitions task status to {@code DONE} or back to {@code NOT_DONE} (US 10).
     * Rejects setting the already active status.
     */
    public Task changeTaskStatus(long ownerId, long taskId, TaskStatus targetStatus) {
        Task task = requireOwnedTask(ownerId, taskId);
        task.changeStatus(targetStatus);
        return taskRepository.save(task);
    }

    /**
     * Deletes an owned task in either status only when {@code confirmed} is {@code true} (US 11).
     *
     * @return {@code true} if deleted, {@code false} if user cancelled confirmation
     */
    public boolean deleteTask(long ownerId, long taskId, boolean confirmed) {
        Task task = requireOwnedTask(ownerId, taskId);
        if (!confirmed) {
            return false;
        }
        return taskRepository.deleteById(task.getId());
    }

    /**
     * Returns all overdue {@code NOT_DONE} tasks across all lists owned by the user,
     * paired with their list names and ordered by the injected {@link TaskSortStrategy} (US 12).
     */
    public List<OverdueTaskItem> getOverdueTasks(long ownerId) {
        LocalDate today = LocalDate.now(clock);
        Map<Long, String> listNames = listRepository.findAllByOwnerId(ownerId).stream()
                .collect(Collectors.toMap(TodoList::getId, TodoList::getName));

        List<OverdueTaskItem> overdue = taskRepository.findAllByOwnerId(ownerId).stream()
                .filter(task -> task.isOverdue(today))
                .map(task -> {
                    String listName = listNames.getOrDefault(task.getListId(), "نامشخص");
                    return new OverdueTaskItem(
                            task.getId(),
                            task.getListId(),
                            listName,
                            task.getTitle(),
                            task.getPriority(),
                            task.getDueDate(),
                            task.getStatus()
                    );
                })
                .toList();

        return overdueSortStrategy.sort(overdue);
    }

    private TodoList requireOwnedList(long ownerId, long listId) {
        return listRepository.findById(listId)
                .filter(list -> list.isOwnedBy(ownerId))
                .orElseThrow(ResourceNotFoundException::new);
    }

    private Task requireOwnedTask(long ownerId, long taskId) {
        return taskRepository.findById(taskId)
                .filter(task -> task.isOwnedBy(ownerId))
                .orElseThrow(ResourceNotFoundException::new);
    }
}
