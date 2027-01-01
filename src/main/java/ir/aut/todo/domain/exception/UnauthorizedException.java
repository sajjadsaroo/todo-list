package ir.aut.todo.domain.exception;

public class UnauthorizedException extends DomainException {
    public static final String DEFAULT_MESSAGE = "برای انجام این عملیات باید ابتدا وارد حساب کاربری شوید.";

    public UnauthorizedException() {
        super(DEFAULT_MESSAGE);
    }

    public UnauthorizedException(String message) {
        super(message);
    }
}
