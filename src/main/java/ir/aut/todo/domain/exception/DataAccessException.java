package ir.aut.todo.domain.exception;

/**
 * Thrown when an underlying persistence/storage operation fails.
 * Explicitly distinguishes data-access failures from empty search results
 * (such as {@code Optional.empty()} or an empty {@code List}).
 */
public class DataAccessException extends DomainException {
    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
