package ir.aut.todo.domain.exception;

public class NotFoundException extends DomainException {
    public static final String DEFAULT_MESSAGE = "مورد یافت نشد";

    public NotFoundException() {
        super(DEFAULT_MESSAGE);
    }

    public NotFoundException(String message) {
        super(message);
    }
}
