package ir.aut.todo.cli;

import ir.aut.todo.domain.exception.DataAccessException;
import ir.aut.todo.domain.exception.DomainException;
import ir.aut.todo.domain.model.User;
import ir.aut.todo.service.AuthService;

import java.util.Objects;
import java.util.Optional;

/**
 * Top-level CLI menu router coordinating specialized CLI handlers.
 * Accesses data strictly through application service interfaces.
 */
public class ConsoleUi {
    private final AuthService authService;
    private final AuthCliHandler authCliHandler;
    private final TaskListCliHandler taskListCliHandler;
    private final TaskCliHandler taskCliHandler;
    private final ConsoleIo io;

    public ConsoleUi(AuthService authService,
                     AuthCliHandler authCliHandler,
                     TaskListCliHandler taskListCliHandler,
                     TaskCliHandler taskCliHandler,
                     ConsoleIo io) {
        this.authService = Objects.requireNonNull(authService, "authService must not be null");
        this.authCliHandler = Objects.requireNonNull(authCliHandler, "authCliHandler must not be null");
        this.taskListCliHandler = Objects.requireNonNull(taskListCliHandler, "taskListCliHandler must not be null");
        this.taskCliHandler = Objects.requireNonNull(taskCliHandler, "taskCliHandler must not be null");
        this.io = Objects.requireNonNull(io, "io must not be null");
    }

    public void run() {
        io.println("=== سامانه مدیریت کارهای روزانه (To Do List) ===");
        boolean running = true;
        while (running) {
            Optional<User> current = authService.getCurrentUser();
            if (current.isEmpty()) {
                running = handleGuestMenu();
            } else {
                running = handleUserMenu(current.get());
            }
        }
        io.println("خروج از برنامه انجام شد.");
    }

    private boolean handleGuestMenu() {
        io.println("\n--- منوی مهمان ---");
        io.println("1. ثبت‌نام");
        io.println("2. ورود");
        io.println("0. خروج از برنامه");
        String choice = io.readLine("انتخاب شما: ");
        if (choice == null) {
            return false;
        }
        return executeSafely(() -> switch (choice.trim()) {
            case "1" -> {
                authCliHandler.handleRegister();
                yield true;
            }
            case "2" -> {
                authCliHandler.handleLogin();
                yield true;
            }
            case "0" -> false;
            default -> {
                io.println("گزینه نامعتبر است.");
                yield true;
            }
        });
    }

    private boolean handleUserMenu(User user) {
        io.println("\n--- منوی کاربر (" + user.getUsername() + ") ---");
        io.println("1. ایجاد فهرست");
        io.println("2. مشاهده فهرست‌ها");
        io.println("3. حذف فهرست");
        io.println("4. افزودن کار");
        io.println("5. مشاهده کارهای یک فهرست");
        io.println("6. ویرایش کار");
        io.println("7. تغییر وضعیت کار");
        io.println("8. حذف کار");
        io.println("9. مشاهده کارهای عقب‌افتاده");
        io.println("10. خروج از حساب کاربری");
        io.println("0. خروج از برنامه");
        String choice = io.readLine("انتخاب شما: ");
        if (choice == null) {
            return false;
        }
        return executeSafely(() -> switch (choice.trim()) {
            case "1" -> {
                taskListCliHandler.handleCreateList();
                yield true;
            }
            case "2" -> {
                taskListCliHandler.handleViewLists();
                yield true;
            }
            case "3" -> {
                taskListCliHandler.handleDeleteList();
                yield true;
            }
            case "4" -> {
                taskCliHandler.handleAddTask();
                yield true;
            }
            case "5" -> {
                taskCliHandler.handleViewTasksOfList();
                yield true;
            }
            case "6" -> {
                taskCliHandler.handleEditTask();
                yield true;
            }
            case "7" -> {
                taskCliHandler.handleChangeTaskStatus();
                yield true;
            }
            case "8" -> {
                taskCliHandler.handleDeleteTask();
                yield true;
            }
            case "9" -> {
                taskCliHandler.handleViewOverdueTasks();
                yield true;
            }
            case "10" -> {
                authCliHandler.handleLogout();
                yield true;
            }
            case "0" -> false;
            default -> {
                io.println("گزینه نامعتبر است.");
                yield true;
            }
        });
    }

    private boolean executeSafely(MenuAction action) {
        try {
            return action.execute();
        } catch (DataAccessException e) {
            io.println("خطای دسترسی به داده‌ها: " + e.getMessage());
            return true;
        } catch (DomainException e) {
            io.println("خطا: " + e.getMessage());
            return true;
        }
    }

    @FunctionalInterface
    private interface MenuAction {
        boolean execute();
    }
}
