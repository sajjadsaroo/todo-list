package ir.aut.todo.cli;

import ir.aut.todo.domain.exception.ValidationException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * UTF-8 console input/output helper used by CLI handlers.
 */
public class ConsoleIo {
    private final BufferedReader reader;
    private final PrintStream out;

    public ConsoleIo(InputStream in, PrintStream out) {
        this.reader = new BufferedReader(new InputStreamReader(
                Objects.requireNonNull(in, "in must not be null"), StandardCharsets.UTF_8));
        this.out = Objects.requireNonNull(out, "out must not be null");
    }

    public void println(String message) {
        out.println(message);
    }

    public String readLine(String prompt) {
        out.print(prompt);
        out.flush();
        try {
            return reader.readLine();
        } catch (IOException e) {
            throw new IllegalStateException("خطا در خواندن ورودی", e);
        }
    }

    public String requireInput(String prompt) {
        String line = readLine(prompt);
        return line == null ? "" : line;
    }

    public long readLong(String prompt) {
        String line = requireInput(prompt);
        try {
            return Long.parseLong(line.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("شناسه باید یک عدد صحیح باشد.");
        }
    }
}
