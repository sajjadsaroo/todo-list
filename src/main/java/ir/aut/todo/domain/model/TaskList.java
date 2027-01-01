package ir.aut.todo.domain.model;

import java.util.Objects;

public class TaskList {
    private final Long id;
    private final Long ownerId;
    private final String name;

    public TaskList(Long id, Long ownerId, String name) {
        this.id = id;
        this.ownerId = Objects.requireNonNull(ownerId, "ownerId must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null");
    }

    public Long getId() {
        return id;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public String getName() {
        return name;
    }

    public boolean isOwnedBy(Long userId) {
        return userId != null && ownerId.equals(userId);
    }
}
