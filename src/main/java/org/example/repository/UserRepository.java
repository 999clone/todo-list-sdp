package org.example.repository;

import org.example.model.entity.User;
import org.example.model.value.Username;

import java.util.Optional;

/**
 * Persistence contract for {@link User} entities (DIP &amp; ISP).
 *
 * <p>Only operations required by the application use cases (US 1, US 2) are declared;
 * unused CRUD operations such as {@code deleteById} are intentionally omitted (ISP).
 *
 * <p><b>Empty vs. Failure Contract:</b> Lookup methods return {@link Optional#empty()}
 * when the search completes with no matching user, and throw {@link DataAccessException}
 * only when the underlying data store fails to execute the operation.
 */
public interface UserRepository {

    /**
     * Generates the next strictly positive, unique user identifier.
     *
     * @return a unique positive identifier
     * @throws DataAccessException if identifier generation fails
     */
    long nextId();

    /**
     * Finds a user by unique identifier.
     *
     * @param id the user identifier
     * @return an {@link Optional} containing a detached snapshot of the user,
     *         or {@link Optional#empty()} if no user exists with that id (never {@code null})
     * @throws DataAccessException if reading from the data source fails
     */
    Optional<User> findById(long id);

    /**
     * Finds a user by normalized {@link Username} (case-insensitive trimmed equality).
     *
     * @param username the non-null normalized username
     * @return an {@link Optional} containing a detached snapshot of the user,
     *         or {@link Optional#empty()} if no user matches (never {@code null})
     * @throws DataAccessException if reading from the data source fails
     */
    Optional<User> findByUsername(Username username);

    /**
     * Checks whether a user with the given normalized username already exists.
     *
     * @param username the non-null normalized username
     * @return {@code true} if present, {@code false} if no matching user exists
     * @throws DataAccessException if reading from the data source fails
     */
    boolean existsByUsername(Username username);

    /**
     * Inserts or replaces a user snapshot keyed by {@link User#getId()}.
     *
     * @param user the non-null user to persist
     * @return a detached snapshot of the persisted user
     * @throws DataAccessException if writing to the data source fails
     */
    User save(User user);
}
