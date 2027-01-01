package ir.aut.todo.domain.model;

import java.util.Objects;

public class User {
    private final Long id;
    private final String username;
    private final String passwordHash;

    public User(Long id, String username, String passwordHash) {
        this.id = id;
        this.username = Objects.requireNonNull(username, "username must not be null");
        this.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash must not be null");
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public boolean hasUsername(String candidate) {
        return candidate != null && username.equals(candidate.trim());
    }
}
