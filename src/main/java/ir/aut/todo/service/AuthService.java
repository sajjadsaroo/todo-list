package ir.aut.todo.service;

import ir.aut.todo.domain.model.User;

import java.util.Optional;

/**
 * Application service contract for user account management (US1-US3).
 */
public interface AuthService {
    User register(String rawUsername, String rawPassword);

    User login(String rawUsername, String rawPassword);

    void logout();

    Optional<User> getCurrentUser();
}
