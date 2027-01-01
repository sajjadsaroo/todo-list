package ir.aut.todo.cli;

import ir.aut.todo.domain.model.DueDate;
import ir.aut.todo.domain.model.OverdueTaskView;
import ir.aut.todo.domain.model.Task;
import ir.aut.todo.service.TaskService;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * CLI handler for task operations and overdue queries (US7-US12).
 */
public class TaskCliHandler {
    private final TaskService taskService;
    private final ConsoleIo io;

    public TaskCliHandler(TaskService taskService, ConsoleIo io) {
        this.taskService = Objects.requireNonNull(taskService, "taskService must not be null");
        this.io = Objects.requireNonNull(io, "io must not be null");
    }

    public void handleAddTask() {
        long listId = io.readLong("شناسه فهرست: ");
        String title = io.requireInput("عنوان کار (۱ تا ۸۰ نویسه): ");
        String priority = io.requireInput("اولویت (کم / متوسط / زیاد): ");
        String dueDate = io.requireInput("مهلت میلادی YYYY-MM-DD (خالی برای بدون مهلت): ");
        Task task = taskService.addTask(listId, title, priority, dueDate);
        io.println("کار با موفقیت افزوده شد. شناسه: " + task.getId());
    }

    public void handleViewTasksOfList() {
        long listId = io.readLong("شناسه فهرست: ");
        List<Task> tasks = taskService.getTasksOfList(listId);
        if (tasks.isEmpty()) {
            io.println("این فهرست هیچ کاری ندارد.");
            return;
        }
        for (Task task : tasks) {
            String due = task.getDueDate() == null ? DueDate.EMPTY_LABEL : task.getDueDate().format();
            io.println("شناسه: " + task.getId()
                    + " | عنوان: " + task.getTitle()
                    + " | اولویت: " + task.getPriority().getLabel()
                    + " | مهلت: " + due
                    + " | وضعیت: " + task.getStatus().getLabel());
        }
    }

    public void handleEditTask() {
        long taskId = io.readLong("شناسه کار: ");
        String title = io.requireInput("عنوان جدید (۱ تا ۸۰ نویسه): ");
        String priority = io.requireInput("اولویت جدید (کم / متوسط / زیاد): ");
        String dueDate = io.requireInput("مهلت جدید YYYY-MM-DD (خالی یا - برای حذف مهلت): ");
        Task task = taskService.editTask(taskId, title, priority, dueDate);
        io.println("کار با شناسه " + task.getId() + " با موفقیت ویرایش شد.");
    }

    public void handleChangeTaskStatus() {
        long taskId = io.readLong("شناسه کار: ");
        String status = io.requireInput("وضعیت جدید (انجام‌نشده / انجام‌شده): ");
        Task task = taskService.changeStatus(taskId, status);
        io.println("وضعیت کار به «" + task.getStatus().getLabel() + "» تغییر یافت.");
    }

    public void handleDeleteTask() {
        long taskId = io.readLong("شناسه کار: ");
        // Verify existence and ownership before prompting for confirmation.
        Task task = taskService.getOwnedTask(taskId);
        String answer = io.readLine("آیا از حذف کار «" + task.getTitle() + "» مطمئن هستید؟ (بله/خیر): ");
        if (answer != null && isConfirmed(answer)) {
            taskService.deleteTask(taskId);
            io.println("کار با موفقیت حذف شد.");
        } else {
            io.println("حذف کار لغو شد.");
        }
    }

    public void handleViewOverdueTasks() {
        List<OverdueTaskView> overdueTasks = taskService.getOverdueTasks();
        if (overdueTasks.isEmpty()) {
            io.println("کار عقب‌افتاده‌ای وجود ندارد.");
            return;
        }
        io.println("کارهای عقب‌افتاده:");
        for (OverdueTaskView item : overdueTasks) {
            io.println("شناسه: " + item.taskId()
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
}
