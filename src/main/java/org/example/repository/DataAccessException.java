package org.example.repository;

/**
 * Unchecked exception signaling a storage, I/O, or infrastructure failure during data access.
 *
 * <p>Repository lookup contracts strictly distinguish between:
 * <ul>
 *     <li><b>Empty result</b>: query completed successfully and matched nothing
 *         (returns {@code Optional.empty()} or an empty immutable {@code List}).</li>
 *     <li><b>Data access failure</b>: query or command could not complete due to an
 *         underlying persistence error (throws {@link DataAccessException}).</li>
 * </ul>
 */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
