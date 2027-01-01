package org.example.service;

import org.example.model.entity.TodoList;
import org.example.model.enums.TaskStatus;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.ResourceNotFoundException;
import org.example.model.value.TodoListSummary;
import org.example.repository.TaskRepository;
import org.example.repository.TodoListRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Application service managing user-owned task lists (US 4, US 5, US 6).
 *
 * <p>Receives {@link TodoListRepository}, {@link TaskRepository}, and {@link Clock} via
 * constructor injection (DIP). Remaining task counts are computed dynamically from
 * {@link TaskRepository} so US 5 always stays consistent after US 10 and US 11.
 */
public class TodoListService {
    private final TodoListRepository listRepository;
    private final TaskRepository taskRepository;
    private final Clock clock;

    public TodoListService(TodoListRepository listRepository,
                           TaskRepository taskRepository,
                           Clock clock) {
        this.listRepository = Objects.requireNonNull(listRepository, "listRepository must not be null");
        this.taskRepository = Objects.requireNonNull(taskRepository, "taskRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    /**
     * Creates a new list with a unique trimmed name (1..40 chars) for the owner (US 4).
     */
    public TodoList createList(long ownerId, String rawName) {
        String validatedName = TodoList.normalizeAndValidateName(rawName);
        String canonicalName = validatedName.toLowerCase(Locale.ROOT);

        if (listRepository.existsByOwnerIdAndCanonicalName(ownerId, canonicalName)) {
            throw new BusinessRuleException("شما قبلاً فهرستی با این نام ایجاد کرده‌اید.");
        }

        TodoList newList = new TodoList(
                listRepository.nextId(),
                ownerId,
                validatedName,
                LocalDateTime.now(clock)
        );
        return listRepository.save(newList);
    }

    /**
     * Returns all lists owned by the user together with their remaining {@code NOT_DONE} count (US 5).
     * Empty lists are included with count {@code 0}.
     */
    public List<TodoListSummary> getUserLists(long ownerId) {
        List<TodoList> lists = listRepository.findAllByOwnerId(ownerId);
        return lists.stream()
                .map(list -> {
                    int pendingCount = Math.toIntExact(
                            taskRepository.countByListIdAndStatus(list.getId(), TaskStatus.NOT_DONE)
                    );
                    return new TodoListSummary(list.getId(), list.getName(), pendingCount);
                })
                .toList();
    }

    /**
     * Deletes a list only if it belongs to the user and contains zero tasks of any status (US 6).
     *
     * @throws ResourceNotFoundException if the list does not exist or belongs to another user
     * @throws BusinessRuleException     if the list contains at least one task (including DONE tasks)
     */
    public void deleteList(long ownerId, long listId) {
        TodoList list = listRepository.findById(listId)
                .filter(existing -> existing.isOwnedBy(ownerId))
                .orElseThrow(ResourceNotFoundException::new);

        long totalTasks = taskRepository.countByListId(list.getId());
        if (totalTasks > 0) {
            throw new BusinessRuleException(
                    "فقط فهرست خالی قابل حذف است؛ وجود حتی یک کار (حتی کار انجام‌شده) مانع حذف فهرست می‌شود."
            );
        }
        listRepository.deleteById(list.getId());
    }
}
