package org.example.repository.inmemory;

import org.example.model.entity.TodoList;
import org.example.repository.TodoListRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe in-memory implementation of {@link TodoListRepository}.
 * Stores and returns detached snapshots and immutable lists.
 */
public class InMemoryTodoListRepository implements TodoListRepository {
    private final Map<Long, TodoList> storage = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    @Override
    public long nextId() {
        return idSequence.getAndIncrement();
    }

    @Override
    public Optional<TodoList> findById(long id) {
        TodoList found = storage.get(id);
        return found != null ? Optional.of(found.copy()) : Optional.empty();
    }

    @Override
    public List<TodoList> findAllByOwnerId(long ownerId) {
        return storage.values().stream()
                .filter(list -> list.isOwnedBy(ownerId))
                .sorted(Comparator.comparingLong(TodoList::getId))
                .map(TodoList::copy)
                .toList();
    }

    @Override
    public boolean existsByOwnerIdAndCanonicalName(long ownerId, String canonicalName) {
        Objects.requireNonNull(canonicalName, "canonicalName must not be null");
        String target = canonicalName.trim().toLowerCase(Locale.ROOT);
        return storage.values().stream()
                .filter(list -> list.isOwnedBy(ownerId))
                .anyMatch(list -> list.getName().toLowerCase(Locale.ROOT).equals(target));
    }

    @Override
    public TodoList save(TodoList todoList) {
        Objects.requireNonNull(todoList, "todoList must not be null");
        TodoList snapshot = todoList.copy();
        storage.put(snapshot.getId(), snapshot);
        return snapshot.copy();
    }

    @Override
    public boolean deleteById(long id) {
        return storage.remove(id) != null;
    }
}
