package org.example.repository;

import org.example.model.entity.Task;
import org.example.model.enums.TaskStatus;

import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for {@link Task} entities (DIP &amp; ISP).
 *
 * <p><b>Empty vs. Failure Contract:</b> Lookup methods return {@link Optional#empty()} or an
 * empty immutable {@link List} when a query completes with no matching tasks; they throw
 * {@link DataAccessException} only when the underlying data store fails.
 */
public interface TaskRepository {

    /**
     * Generates the next strictly positive, monotonically increasing, unique task identifier.
     *
     * @return a unique positive identifier
     * @throws DataAccessException if identifier generation fails
     */
    long nextId();

    /**
     * Finds a task by its unique identifier.
     *
     * @param id the task identifier
     * @return an {@link Optional} containing a detached snapshot of the task,
     *         or {@link Optional#empty()} if no task exists with that id (never {@code null})
     * @throws DataAccessException if reading from the data source fails
     */
    Optional<Task> findById(long id);

    /**
     * Returns all tasks inside the specified list owned by the given user,
     * ordered by ascending task identifier.
     *
     * @param listId  the target list identifier
     * @param ownerId the owning user's identifier
     * @return an immutable list of detached {@link Task} snapshots,
     *         or an empty list if none exist (never {@code null})
     * @throws DataAccessException if reading from the data source fails
     */
    List<Task> findByListIdAndOwnerId(long listId, long ownerId);

    /**
     * Returns all tasks owned by the given user across all lists.
     *
     * @param ownerId the owning user's identifier
     * @return an immutable list of detached {@link Task} snapshots,
     *         or an empty list if the user has no tasks (never {@code null})
     * @throws DataAccessException if reading from the data source fails
     */
    List<Task> findAllByOwnerId(long ownerId);

    /**
     * Counts all tasks (in both {@code NOT_DONE} and {@code DONE} statuses) inside a list.
     * Used by US 6 to ensure only completely empty lists can be deleted.
     *
     * @param listId the list identifier
     * @return total number of tasks in the list (0 if empty)
     * @throws DataAccessException if reading from the data source fails
     */
    long countByListId(long listId);

    /**
     * Counts tasks inside a list matching the given status.
     * Used by US 5 to display remaining {@code NOT_DONE} tasks.
     *
     * @param listId the list identifier
     * @param status the status filter (non-null)
     * @return count of matching tasks (0 if none)
     * @throws DataAccessException if reading from the data source fails
     */
    long countByListIdAndStatus(long listId, TaskStatus status);

    /**
     * Inserts or updates a {@link Task} snapshot keyed by {@link Task#getId()}.
     *
     * @param task the non-null task to persist
     * @return a detached snapshot of the persisted task
     * @throws DataAccessException if writing to the data source fails
     */
    Task save(Task task);

    /**
     * Removes the task with the given identifier if present.
     *
     * @param id the task identifier
     * @return {@code true} if a task was removed, {@code false} if no task existed with that id
     * @throws DataAccessException if deleting from the data source fails
     */
    boolean deleteById(long id);
}
