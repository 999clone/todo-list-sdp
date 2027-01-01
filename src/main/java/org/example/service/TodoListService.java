package org.example.service;

import org.example.model.entity.TodoList;
import org.example.model.enums.TaskStatus;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.ResourceNotFoundException;
import org.example.model.value.TodoListSummary;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Initial (v1) list management service covering US 4, US 5, and US 6.
 */
public class TodoListService {
    private final InMemoryDataStore dataStore;

    public TodoListService(InMemoryDataStore dataStore) {
        this.dataStore = dataStore;
    }

    public TodoList createList(long ownerId, String rawName) {
        String validatedName = TodoList.normalizeAndValidateName(rawName);
        String canonical = validatedName.toLowerCase(Locale.ROOT);

        boolean duplicate = dataStore.lists.values().stream()
                .filter(l -> l.isOwnedBy(ownerId))
                .anyMatch(l -> l.getName().toLowerCase(Locale.ROOT).equals(canonical));
        if (duplicate) {
            throw new BusinessRuleException("شما قبلاً فهرستی با این نام ایجاد کرده‌اید.");
        }

        TodoList list = new TodoList(dataStore.nextListId(), ownerId, validatedName, LocalDateTime.now());
        dataStore.lists.put(list.getId(), list);
        return list;
    }

    public List<TodoListSummary> getUserLists(long ownerId) {
        return dataStore.lists.values().stream()
                .filter(l -> l.isOwnedBy(ownerId))
                .sorted(Comparator.comparingLong(TodoList::getId))
                .map(list -> {
                    int pending = (int) dataStore.tasks.values().stream()
                            .filter(t -> t.isOwnedBy(ownerId)
                                    && t.getListId() == list.getId()
                                    && t.getStatus() == TaskStatus.NOT_DONE)
                            .count();
                    return new TodoListSummary(list.getId(), list.getName(), pending);
                })
                .toList();
    }

    public void deleteList(long ownerId, long listId) {
        TodoList list = dataStore.lists.get(listId);
        if (list == null || !list.isOwnedBy(ownerId)) {
            throw new ResourceNotFoundException();
        }
        long totalTasks = dataStore.tasks.values().stream()
                .filter(t -> t.getListId() == listId)
                .count();
        if (totalTasks > 0) {
            throw new BusinessRuleException(
                    "فقط فهرست خالی قابل حذف است؛ وجود حتی یک کار (حتی کار انجام‌شده) مانع حذف فهرست می‌شود."
            );
        }
        dataStore.lists.remove(listId);
    }
}
