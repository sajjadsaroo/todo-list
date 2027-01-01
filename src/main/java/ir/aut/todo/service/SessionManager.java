package ir.aut.todo.service;

import ir.aut.todo.domain.model.User;

import java.util.Optional;

/**
 * Manages the currently authenticated user session (SRP & ISP).
 */
public interface SessionManager {
    void startSession(User user);

    void clearSession();

    Optional<User> getCurrentUser();

    User requireCurrentUser();
}
