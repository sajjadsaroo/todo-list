package ir.aut.todo.bootstrap;

import ir.aut.todo.cli.ConsoleUi;
import ir.aut.todo.model.Task;
import ir.aut.todo.service.AuthService;
import ir.aut.todo.service.TaskListService;
import ir.aut.todo.service.TaskService;

import java.io.InputStream;
import java.io.PrintStream;
import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Initial application bootstrap (Stage 2).
 */
public class Application {
    private final AuthService authService;
    private final TaskListService taskListService;
    private final TaskService taskService;
    private final ConsoleUi consoleUi;

    public Application(InputStream in, PrintStream out, Clock clock) {
        Map<Long, Task> sharedTasks = new LinkedHashMap<>();
        this.authService = new AuthService();
        this.taskListService = new TaskListService(authService, sharedTasks);
        this.taskService = new TaskService(authService, taskListService, sharedTasks, clock);
        this.consoleUi = new ConsoleUi(authService, taskListService, taskService, in, out);
    }

    public AuthService authService() {
        return authService;
    }

    public TaskListService taskListService() {
        return taskListService;
    }

    public TaskService taskService() {
        return taskService;
    }

    public void run() {
        consoleUi.run();
    }
}
