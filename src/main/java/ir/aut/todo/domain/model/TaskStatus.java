package ir.aut.todo.domain.model;

import ir.aut.todo.domain.exception.ValidationException;

import java.util.Locale;

public enum TaskStatus {
    PENDING("انجام‌نشده"),
    DONE("انجام‌شده");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static TaskStatus parse(String raw) {
        if (raw == null) {
            throw new ValidationException("وضعیت باید انجام‌نشده یا انجام‌شده باشد.");
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT).replace('\u200c', ' ');
        return switch (normalized) {
            case "انجام نشده", "انجامنشده", "pending", "1" -> PENDING;
            case "انجام شده", "انجامشده", "done", "2" -> DONE;
            default -> throw new ValidationException("وضعیت نامعتبر است. یکی از مقادیر انجام‌نشده یا انجام‌شده را وارد کنید.");
        };
    }

    @Override
    public String toString() {
        return label;
    }
}
