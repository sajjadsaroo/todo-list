package ir.aut.todo.domain.model;

import ir.aut.todo.domain.exception.ValidationException;

import java.util.Locale;

public enum Priority {
    LOW("کم"),
    MEDIUM("متوسط"),
    HIGH("زیاد");

    private final String label;

    Priority(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static Priority parse(String raw) {
        if (raw == null) {
            throw new ValidationException("اولویت باید یکی از مقادیر کم، متوسط یا زیاد باشد.");
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "کم", "low", "1" -> LOW;
            case "متوسط", "medium", "2" -> MEDIUM;
            case "زیاد", "high", "3" -> HIGH;
            default -> throw new ValidationException("اولویت نامعتبر است. یکی از مقادیر کم، متوسط یا زیاد را وارد کنید.");
        };
    }

    @Override
    public String toString() {
        return label;
    }
}
