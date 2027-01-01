package org.example.repository;

import org.example.model.entity.TodoList;

import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for {@link TodoList} entities (DIP &amp; ISP).
 *
 * <p><b>Empty vs. Failure Contract:</b> Lookup methods return {@link Optional#empty()} or an
 * empty immutable {@link List} when a query completes with no matching records; they throw
 * {@link DataAccessException} only when the underlying data store fails.
 */
public interface TodoListRepository {

    /**
     * Generates the next strictly positive, unique list identifier.
     *
     * @return a unique positive identifier
     * @throws DataAccessException if identifier generation fails
     */
    long nextId();

    /**
     * Finds a list by its unique identifier.
     *
     * @param id the list identifier
     * @return an {@link Optional} containing a detached snapshot of the list,
     *         or {@link Optional#empty()} if no list exists with that id (never {@code null})
     * @throws DataAccessException if reading from the data source fails
     */
    Optional<TodoList> findById(long id);

    /**
     * Returns all lists belonging to the given owner ordered by ascending identifier.
     *
     * @param ownerId the owning user's identifier
     * @return an immutable list of detached {@link TodoList} snapshots,
     *         or an empty list if the user owns no lists (never {@code null})
     * @throws DataAccessException if reading from the data source fails
     */
    List<TodoList> findAllByOwnerId(long ownerId);

    /**
     * Checks whether the given user already owns a list with the given canonical name.
     *
     * @param ownerId       the owning user's identifier
     * @param canonicalName the trimmed, case-folded list name
     * @return {@code true} if a matching list exists, {@code false} otherwise
     * @throws DataAccessException if reading from the data source fails
     */
    boolean existsByOwnerIdAndCanonicalName(long ownerId, String canonicalName);

    /**
     * Inserts or updates a {@link TodoList} snapshot keyed by {@link TodoList#getId()}.
     *
     * @param todoList the non-null list to persist
     * @return a detached snapshot of the persisted list
     * @throws DataAccessException if writing to the data source fails
     */
    TodoList save(TodoList todoList);

    /**
     * Removes the list with the given identifier if present.
     *
     * @param id the list identifier
     * @return {@code true} if a list was removed, {@code false} if no list existed with that id
     * @throws DataAccessException if deleting from the data source fails
     */
    boolean deleteById(long id);
}
