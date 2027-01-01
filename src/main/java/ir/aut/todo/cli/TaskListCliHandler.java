package ir.aut.todo.cli;

import ir.aut.todo.domain.model.TaskList;
import ir.aut.todo.domain.model.TaskListSummary;
import ir.aut.todo.service.TaskListService;

import java.util.List;
import java.util.Objects;

/**
 * CLI handler for task list operations (US4-US6).
 */
public class TaskListCliHandler {
    private final TaskListService taskListService;
    private final ConsoleIo io;

    public TaskListCliHandler(TaskListService taskListService, ConsoleIo io) {
        this.taskListService = Objects.requireNonNull(taskListService, "taskListService must not be null");
        this.io = Objects.requireNonNull(io, "io must not be null");
    }

    public void handleCreateList() {
        String name = io.requireInput("نام فهرست (۱ تا ۴۰ نویسه): ");
        TaskList list = taskListService.createList(name);
        io.println("فهرست با موفقیت ایجاد شد. شناسه: " + list.getId() + " | نام: " + list.getName());
    }

    public void handleViewLists() {
        List<TaskListSummary> summaries = taskListService.getMyLists();
        if (summaries.isEmpty()) {
            io.println("هیچ فهرستی ثبت نشده است.");
            return;
        }
        io.println("فهرست‌های شما:");
        for (TaskListSummary summary : summaries) {
            io.println("شناسه: " + summary.id()
                    + " | نام: " + summary.name()
                    + " | کارهای انجام‌نشده: " + summary.pendingTaskCount());
        }
    }

    public void handleDeleteList() {
        long listId = io.readLong("شناسه فهرست: ");
        taskListService.deleteList(listId);
        io.println("فهرست با موفقیت حذف شد.");
    }
}
