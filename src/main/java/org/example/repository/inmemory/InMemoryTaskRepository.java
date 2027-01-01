package org.example.repository.inmemory;

import org.example.model.entity.Task;
import org.example.model.enums.TaskStatus;
import org.example.repository.TaskRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe in-memory implementation of {@link TaskRepository}.
 * Stores and returns detached snapshots and immutable lists.
 */
public class InMemoryTaskRepository implements TaskRepository {
    private final Map<Long, Task> storage = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    @Override
    public long nextId() {
        return idSequence.getAndIncrement();
    }

    @Override
    public Optional<Task> findById(long id) {
        Task found = storage.get(id);
        return found != null ? Optional.of(found.copy()) : Optional.empty();
    }

    @Override
    public List<Task> findByListIdAndOwnerId(long listId, long ownerId) {
        return storage.values().stream()
                .filter(task -> task.getListId() == listId && task.isOwnedBy(ownerId))
                .sorted(Comparator.comparingLong(Task::getId))
                .map(Task::copy)
                .toList();
    }

    @Override
    public List<Task> findAllByOwnerId(long ownerId) {
        return storage.values().stream()
                .filter(task -> task.isOwnedBy(ownerId))
                .sorted(Comparator.comparingLong(Task::getId))
                .map(Task::copy)
                .toList();
    }

    @Override
    public long countByListId(long listId) {
        return storage.values().stream()
                .filter(task -> task.getListId() == listId)
                .count();
    }

    @Override
    public long countByListIdAndStatus(long listId, TaskStatus status) {
        Objects.requireNonNull(status, "status must not be null");
        return storage.values().stream()
                .filter(task -> task.getListId() == listId && task.getStatus() == status)
                .count();
    }

    @Override
    public Task save(Task task) {
        Objects.requireNonNull(task, "task must not be null");
        Task snapshot = task.copy();
        storage.put(snapshot.getId(), snapshot);
        return snapshot.copy();
    }

    @Override
    public boolean deleteById(long id) {
        return storage.remove(id) != null;
    }
}
