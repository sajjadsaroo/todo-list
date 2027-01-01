package ir.aut.todo.domain.exception;

/**
 * Thrown when a repository operation fails (distinct from empty query results).
 */
public class DataAccessException extends DomainException {
    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
