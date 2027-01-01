package ir.aut.todo.bootstrap;

import ir.aut.todo.cli.AuthCliHandler;
import ir.aut.todo.cli.ConsoleIo;
import ir.aut.todo.cli.ConsoleUi;
import ir.aut.todo.cli.TaskCliHandler;
import ir.aut.todo.cli.TaskListCliHandler;
import ir.aut.todo.repository.TaskListRepository;
import ir.aut.todo.repository.TaskRepository;
import ir.aut.todo.repository.UserRepository;
import ir.aut.todo.repository.memory.InMemoryTaskListRepository;
import ir.aut.todo.repository.memory.InMemoryTaskRepository;
import ir.aut.todo.repository.memory.InMemoryUserRepository;
import ir.aut.todo.security.PasswordEncoder;
import ir.aut.todo.security.Pbkdf2PasswordEncoder;
import ir.aut.todo.service.AuthService;
import ir.aut.todo.service.DefaultAuthService;
import ir.aut.todo.service.DefaultTaskListService;
import ir.aut.todo.service.DefaultTaskService;
import ir.aut.todo.service.InMemorySessionManager;
import ir.aut.todo.service.SessionManager;
import ir.aut.todo.service.TaskListService;
import ir.aut.todo.service.TaskService;

import java.io.InputStream;
import java.io.PrintStream;
import java.time.Clock;

/**
 * Composition root wiring repositories, security components, services, and CLI handlers.
 */
public class ApplicationBootstrap {
    private final AuthService authService;
    private final TaskListService taskListService;
    private final TaskService taskService;
    private final ConsoleUi consoleUi;

    public ApplicationBootstrap(InputStream in, PrintStream out, Clock clock) {
        UserRepository userRepository = new InMemoryUserRepository();
        TaskListRepository taskListRepository = new InMemoryTaskListRepository();
        TaskRepository taskRepository = new InMemoryTaskRepository();
        PasswordEncoder passwordEncoder = new Pbkdf2PasswordEncoder();
        SessionManager sessionManager = new InMemorySessionManager();

        this.authService = new DefaultAuthService(userRepository, passwordEncoder, sessionManager);
        this.taskListService = new DefaultTaskListService(taskListRepository, taskRepository, sessionManager);
        this.taskService = new DefaultTaskService(taskRepository, taskListRepository, sessionManager, clock);

        ConsoleIo consoleIo = new ConsoleIo(in, out);
        AuthCliHandler authCliHandler = new AuthCliHandler(authService, consoleIo);
        TaskListCliHandler taskListCliHandler = new TaskListCliHandler(taskListService, consoleIo);
        TaskCliHandler taskCliHandler = new TaskCliHandler(taskService, consoleIo);
        this.consoleUi = new ConsoleUi(authService, authCliHandler, taskListCliHandler, taskCliHandler, consoleIo);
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
