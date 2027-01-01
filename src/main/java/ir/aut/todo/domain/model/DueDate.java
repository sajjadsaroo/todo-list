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

    public static DueDate parseOptional(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || trimmed.equals("-")) {
            return null;
        }
        try {
            return new DueDate(LocalDate.parse(trimmed, STRICT_ISO));
        } catch (DateTimeParseException e) {
            throw new ValidationException("تاریخ مهلت باید یک تاریخ معتبر میلادی در قالب YYYY-MM-DD باشد.");
        }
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
