package ir.aut.todo.domain.model;

import ir.aut.todo.domain.exception.ValidationException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Objects;

public final class DueDate implements Comparable<DueDate> {
    public static final String EMPTY_LABEL = "بدون مهلت";
    private static final DateTimeFormatter STRICT_ISO =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private final LocalDate date;

    public DueDate(LocalDate date) {
        if (date == null) {
            throw new ValidationException("تاریخ مهلت نمی‌تواند خالی باشد.");
        }
        this.date = date;
    }

    /**
     * Parses an optional due date for task creation (US7).
     * Only {@code null} or blank input is treated as no due date; {@code "-"} is rejected.
     */
    public static DueDate parseOptional(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        try {
            return new DueDate(LocalDate.parse(normalizeDigits(trimmed), STRICT_ISO));
        } catch (DateTimeParseException e) {
            throw new ValidationException("تاریخ مهلت باید یک تاریخ معتبر میلادی در قالب YYYY-MM-DD باشد.");
        }
    }

    /**
     * Parses an optional due date for task editing (US9).
     * Accepts {@code null}, blank input, or {@code "-"} to remove an existing due date.
     */
    public static DueDate parseOptionalAllowRemoval(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || trimmed.equals("-")) {
            return null;
        }
        return parseOptional(trimmed);
    }

    private static String normalizeDigits(String input) {
        StringBuilder sb = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char ch = input.charAt(i);
            if (ch >= '\u06F0' && ch <= '\u06F9') {
                sb.append((char) ('0' + (ch - '\u06F0')));
            } else if (ch >= '\u0660' && ch <= '\u0669') {
                sb.append((char) ('0' + (ch - '\u0660')));
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }

    public LocalDate getDate() {
        return date;
    }

    public boolean isBefore(LocalDate referenceDate) {
        Objects.requireNonNull(referenceDate, "referenceDate must not be null");
        return date.isBefore(referenceDate);
    }

    public boolean isValidForCreation(LocalDate today) {
        Objects.requireNonNull(today, "today must not be null");
        return !date.isBefore(today);
    }

    public String format() {
        return date.format(STRICT_ISO);
    }

    @Override
    public int compareTo(DueDate other) {
        return this.date.compareTo(other.date);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DueDate other)) {
            return false;
        }
        return date.equals(other.date);
    }

    @Override
    public int hashCode() {
        return date.hashCode();
    }

    @Override
    public String toString() {
        return format();
    }
}
