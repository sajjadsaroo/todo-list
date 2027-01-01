package ir.aut.todo.service;

import ir.aut.todo.domain.exception.UnauthorizedException;
import ir.aut.todo.domain.model.User;

import java.util.Objects;
import java.util.Optional;

/**
 * In-memory implementation of {@link SessionManager}.
 */
public class InMemorySessionManager implements SessionManager {
    private User currentUser;

    @Override
    public void startSession(User user) {
        this.currentUser = Objects.requireNonNull(user, "user must not be null");
    }

    @Override
    public void clearSession() {
        this.currentUser = null;
    }

    @Override
    public Optional<User> getCurrentUser() {
        return Optional.ofNullable(currentUser);
    }

    @Override
    public User requireCurrentUser() {
        if (currentUser == null) {
            throw new UnauthorizedException();
        }
        return currentUser;
    }
}
