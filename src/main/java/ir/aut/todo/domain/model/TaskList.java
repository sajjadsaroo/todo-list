package ir.aut.todo.domain.model;

import ir.aut.todo.domain.exception.ValidationException;

import java.util.Objects;

public class TaskList {
    public static final int MIN_NAME_LENGTH = 1;
    public static final int MAX_NAME_LENGTH = 40;

    private final Long id;
    private final Long ownerId;
    private final String name;

    public TaskList(Long id, Long ownerId, String name) {
        this.id = id;
        this.ownerId = Objects.requireNonNull(ownerId, "ownerId must not be null");
        this.name = validateName(name);
    }

    public static String validateName(String rawName) {
        if (rawName == null) {
            throw new ValidationException("نام فهرست باید بین ۱ تا ۴۰ نویسه باشد.");
        }
        String trimmed = rawName.trim();
        if (trimmed.length() < MIN_NAME_LENGTH || trimmed.length() > MAX_NAME_LENGTH) {
            throw new ValidationException("نام فهرست پس از حذف فاصله‌های ابتدا و انتها باید بین ۱ تا ۴۰ نویسه باشد.");
        }
        return trimmed;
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
