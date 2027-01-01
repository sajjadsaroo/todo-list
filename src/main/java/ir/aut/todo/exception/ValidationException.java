package ir.aut.todo.exception;

public class ValidationException extends DomainException {
    public ValidationException(String message) {
        super(message);
    }
}
