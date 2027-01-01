package ir.aut.todo.bootstrap;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;

public class Main {
    public static void main(String[] args) {
        PrintStream utf8Out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        ApplicationBootstrap bootstrap = new ApplicationBootstrap(System.in, utf8Out, Clock.systemDefaultZone());
        bootstrap.run();
    }
}
