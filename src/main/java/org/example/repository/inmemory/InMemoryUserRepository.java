package org.example.repository.inmemory;

import org.example.model.entity.User;
import org.example.model.value.Username;
import org.example.repository.UserRepository;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe in-memory implementation of {@link UserRepository}.
 * Stores and returns detached snapshots to prevent unintended aliasing mutations.
 */
public class InMemoryUserRepository implements UserRepository {
    private final Map<Long, User> storage = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    @Override
    public long nextId() {
        return idSequence.getAndIncrement();
    }

    @Override
    public Optional<User> findById(long id) {
        User found = storage.get(id);
        return found != null ? Optional.of(found.copy()) : Optional.empty();
    }

    @Override
    public Optional<User> findByUsername(Username username) {
        Objects.requireNonNull(username, "username must not be null");
        return storage.values().stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst()
                .map(User::copy);
    }

    @Override
    public boolean existsByUsername(Username username) {
        Objects.requireNonNull(username, "username must not be null");
        return storage.values().stream()
                .anyMatch(u -> u.getUsername().equals(username));
    }

    @Override
    public User save(User user) {
        Objects.requireNonNull(user, "user must not be null");
        User snapshot = user.copy();
        storage.put(snapshot.getId(), snapshot);
        return snapshot.copy();
    }
}
