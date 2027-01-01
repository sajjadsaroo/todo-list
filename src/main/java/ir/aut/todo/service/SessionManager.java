package ir.aut.todo.service;

import ir.aut.todo.domain.model.User;

import java.util.Optional;

public interface SessionManager {
    void startSession(User user);

    void clearSession();

    Optional<User> getCurrentUser();

    User requireCurrentUser();
}
