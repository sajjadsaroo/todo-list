package ir.aut.todo.cli;

import ir.aut.todo.exception.DomainException;
import ir.aut.todo.model.DueDate;
import ir.aut.todo.model.OverdueTaskView;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.model.TaskListSummary;
import ir.aut.todo.model.User;
import ir.aut.todo.service.AuthService;
import ir.aut.todo.service.TaskListService;
import ir.aut.todo.service.TaskService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class ConsoleUi {
    private final AuthService authService;
    private final TaskListService taskListService;
    private final TaskService taskService;
    private final BufferedReader reader;
    private final PrintStream out;

    public ConsoleUi(AuthService authService, TaskListService taskListService, TaskService taskService,
                     InputStream in, PrintStream out) {
        this.authService = authService;
        this.taskListService = taskListService;
        this.taskService = taskService;
        this.reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        this.out = out;
    }

    public void run() {
        out.println("=== سامانه مدیریت کارهای روزانه (To Do List) ===");
        boolean running = true;
        while (running) {
            Optional<User> current = authService.getCurrentUser();
            if (current.isEmpty()) {
                running = handleGuestMenu();
            } else {
                running = handleUserMenu(current.get());
            }
        }
        out.println("خروج از برنامه انجام شد.");
    }

    private boolean handleGuestMenu() {
        out.println("\n--- منوی مهمان ---");
        out.println("1. ثبت‌نام");
        out.println("2. ورود");
        out.println("0. خروج از برنامه");
        String choice = readLine("انتخاب شما: ");
        if (choice == null) {
            return false;
        }
        try {
            switch (choice.trim()) {
                case "1" -> register();
                case "2" -> login();
                case "0" -> {
                    return false;
                }
                default -> out.println("گزینه نامعتبر است.");
            }
        } catch (DomainException e) {
            out.println("خطا: " + e.getMessage());
        }
        return true;
    }

    private boolean handleUserMenu(User user) {
        out.println("\n--- منوی کاربر (" + user.getUsername() + ") ---");
        out.println("1. ایجاد فهرست");
        out.println("2. مشاهده فهرست‌ها");
        out.println("3. حذف فهرست");
        out.println("4. افزودن کار");
        out.println("5. مشاهده کارهای یک فهرست");
        out.println("6. ویرایش کار");
        out.println("7. تغییر وضعیت کار");
        out.println("8. حذف کار");
        out.println("9. مشاهده کارهای عقب‌افتاده");
        out.println("10. خروج از حساب کاربری");
        out.println("0. خروج از برنامه");
        String choice = readLine("انتخاب شما: ");
        if (choice == null) {
            return false;
        }
        try {
            switch (choice.trim()) {
                case "1" -> createList();
                case "2" -> viewLists();
                case "3" -> deleteList();
                case "4" -> addTask();
                case "5" -> viewTasksOfList();
                case "6" -> editTask();
                case "7" -> changeTaskStatus();
                case "8" -> deleteTask();
                case "9" -> viewOverdueTasks();
                case "10" -> logout();
                case "0" -> {
                    return false;
                }
                default -> out.println("گزینه نامعتبر است.");
            }
        } catch (DomainException e) {
            out.println("خطا: " + e.getMessage());
        }
        return true;
    }

    private void register() {
        String username = requireInput("نام کاربری: ");
        String password = requireInput("رمز عبور (حداقل ۸ نویسه): ");
        User user = authService.register(username, password);
        out.println("ثبت‌نام با موفقیت انجام شد. شناسه کاربر: " + user.getId());
    }

    private void login() {
        String username = requireInput("نام کاربری: ");
        String password = requireInput("رمز عبور: ");
        User user = authService.login(username, password);
        out.println("ورود موفق. خوش آمدید " + user.getUsername() + "!");
    }

    private void logout() {
        authService.logout();
        out.println("با موفقیت از حساب کاربری خارج شدید.");
    }

    private void createList() {
        String name = requireInput("نام فهرست (۱ تا ۴۰ نویسه): ");
        TaskList list = taskListService.createList(name);
        out.println("فهرست با موفقیت ایجاد شد. شناسه: " + list.getId() + " | نام: " + list.getName());
    }

    private void viewLists() {
        List<TaskListSummary> summaries = taskListService.getMyLists();
        if (summaries.isEmpty()) {
            out.println("هیچ فهرستی ثبت نشده است.");
            return;
        }
        out.println("فهرست‌های شما:");
        for (TaskListSummary summary : summaries) {
            out.println("شناسه: " + summary.id()
                    + " | نام: " + summary.name()
                    + " | کارهای انجام‌نشده: " + summary.pendingTaskCount());
        }
    }

    private void deleteList() {
        long listId = readLong("شناسه فهرست: ");
        taskListService.deleteList(listId);
        out.println("فهرست با موفقیت حذف شد.");
    }

    private void addTask() {
        long listId = readLong("شناسه فهرست: ");
        String title = requireInput("عنوان کار (۱ تا ۸۰ نویسه): ");
        String priority = requireInput("اولویت (کم / متوسط / زیاد): ");
        String dueDate = requireInput("مهلت میلادی YYYY-MM-DD (خالی برای بدون مهلت): ");
        Task task = taskService.addTask(listId, title, priority, dueDate);
        out.println("کار با موفقیت افزوده شد. شناسه: " + task.getId());
    }

    private void viewTasksOfList() {
        long listId = readLong("شناسه فهرست: ");
        List<Task> tasks = taskService.getTasksOfList(listId);
        if (tasks.isEmpty()) {
            out.println("این فهرست هیچ کاری ندارد.");
            return;
        }
        for (Task task : tasks) {
            String due = task.getDueDate() == null ? DueDate.EMPTY_LABEL : task.getDueDate().format();
            out.println("شناسه: " + task.getId()
                    + " | عنوان: " + task.getTitle()
                    + " | اولویت: " + task.getPriority().getLabel()
                    + " | مهلت: " + due
                    + " | وضعیت: " + task.getStatus().getLabel());
        }
    }

    private void editTask() {
        long taskId = readLong("شناسه کار: ");
        String title = requireInput("عنوان جدید (۱ تا ۸۰ نویسه): ");
        String priority = requireInput("اولویت جدید (کم / متوسط / زیاد): ");
        String dueDate = requireInput("مهلت جدید YYYY-MM-DD (خالی یا - برای حذف مهلت): ");
        Task task = taskService.editTask(taskId, title, priority, dueDate);
        out.println("کار با شناسه " + task.getId() + " با موفقیت ویرایش شد.");
    }

    private void changeTaskStatus() {
        long taskId = readLong("شناسه کار: ");
        String status = requireInput("وضعیت جدید (انجام‌نشده / انجام‌شده): ");
        Task task = taskService.changeStatus(taskId, status);
        out.println("وضعیت کار به «" + task.getStatus().getLabel() + "» تغییر یافت.");
    }

    private void deleteTask() {
        long taskId = readLong("شناسه کار: ");
        // Verify existence and ownership before prompting for confirmation.
        Task task = taskService.getOwnedTask(taskId);
        String answer = readLine("آیا از حذف کار «" + task.getTitle() + "» مطمئن هستید؟ (بله/خیر): ");
        if (answer != null && isConfirmed(answer)) {
            taskService.deleteTask(taskId);
            out.println("کار با موفقیت حذف شد.");
        } else {
            out.println("حذف کار لغو شد.");
        }
    }

    private void viewOverdueTasks() {
        List<OverdueTaskView> overdueTasks = taskService.getOverdueTasks();
        if (overdueTasks.isEmpty()) {
            out.println("کار عقب‌افتاده‌ای وجود ندارد.");
            return;
        }
        out.println("کارهای عقب‌افتاده:");
        for (OverdueTaskView item : overdueTasks) {
            out.println("شناسه: " + item.taskId()
                    + " | فهرست: " + item.listName()
                    + " | عنوان: " + item.title()
                    + " | اولویت: " + item.priority().getLabel()
                    + " | مهلت: " + item.dueDate().format());
        }
    }

    private boolean isConfirmed(String answer) {
        String normalized = answer.trim().toLowerCase(Locale.ROOT);
        return normalized.equals("بله") || normalized.equals("آره")
                || normalized.equals("yes") || normalized.equals("y");
    }

    private long readLong(String prompt) {
        String line = requireInput(prompt);
        try {
            return Long.parseLong(line.trim());
        } catch (NumberFormatException e) {
            throw new ir.aut.todo.exception.ValidationException("شناسه باید یک عدد صحیح باشد.");
        }
    }

    private String requireInput(String prompt) {
        String line = readLine(prompt);
        return line == null ? "" : line;
    }

    private String readLine(String prompt) {
        out.print(prompt);
        out.flush();
        try {
            return reader.readLine();
        } catch (IOException e) {
            throw new IllegalStateException("خطا در خواندن ورودی", e);
        }
    }
}
