package ir.aut.todo.service;

import ir.aut.todo.exception.BusinessRuleException;
import ir.aut.todo.exception.NotFoundException;
import ir.aut.todo.exception.ValidationException;
import ir.aut.todo.model.DueDate;
import ir.aut.todo.model.OverdueTaskView;
import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.model.TaskStatus;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Initial in-memory task service (Stage 2).
 */
public class TaskService {
    private static final int MIN_TITLE_LENGTH = 1;
    private static final int MAX_TITLE_LENGTH = 80;

    private final AuthService authService;
    private final TaskListService taskListService;
    private final Map<Long, Task> tasks;
    private final Clock clock;
    private final AtomicLong idSequence = new AtomicLong(1);

    public TaskService(AuthService authService, TaskListService taskListService, Map<Long, Task> tasks, Clock clock) {
        this.authService = authService;
        this.taskListService = taskListService;
        this.tasks = tasks;
        this.clock = clock;
    }

    public Task addTask(long listId, String rawTitle, String rawPriority, String rawDueDate) {
        TaskList list = taskListService.requireOwnedList(listId);
        String title = validateTitle(rawTitle);
        Priority priority = Priority.parse(rawPriority);
        DueDate dueDate = parseAndValidateDueDate(rawDueDate);

        long id = idSequence.getAndIncrement();
        Task task = new Task(id, list.getId(), title, priority, dueDate, TaskStatus.PENDING);
        tasks.put(id, task);
        return task.copy();
    }

    public List<Task> getTasksOfList(long listId) {
        TaskList list = taskListService.requireOwnedList(listId);
        return tasks.values().stream()
                .filter(t -> t.getListId().equals(list.getId()))
                .sorted(Comparator.comparing(Task::getId))
                .map(Task::copy)
                .toList();
    }

    public Task editTask(long taskId, String rawTitle, String rawPriority, String rawDueDate) {
        Task task = requireOwnedTaskEntity(taskId);
        if (!task.isEditable()) {
            throw new BusinessRuleException("فقط کارهای انجام‌نشده قابل ویرایش هستند.");
        }

        // Strict atomic validation: validate every new value before mutating any field.
        String newTitle = validateTitle(rawTitle);
        Priority newPriority = Priority.parse(rawPriority);
        DueDate newDueDate = parseAndValidateDueDate(rawDueDate);

        task.edit(newTitle, newPriority, newDueDate);
        return task.copy();
    }

    public Task changeStatus(long taskId, String rawTargetStatus) {
        Task task = requireOwnedTaskEntity(taskId);
        TaskStatus targetStatus = TaskStatus.parse(rawTargetStatus);
        task.changeStatus(targetStatus);
        return task.copy();
    }

    public Task getOwnedTask(long taskId) {
        return requireOwnedTaskEntity(taskId).copy();
    }

    public void deleteTask(long taskId) {
        Task task = requireOwnedTaskEntity(taskId);
        tasks.remove(task.getId());
    }

    public List<OverdueTaskView> getOverdueTasks() {
        authService.requireCurrentUser();
        Map<Long, TaskList> ownedLists = taskListService.getOwnedListsMap();
        LocalDate today = LocalDate.now(clock);

        return tasks.values().stream()
                .filter(t -> ownedLists.containsKey(t.getListId()) && t.isOverdue(today))
                .sorted(Comparator.comparing(Task::getDueDate).thenComparing(Task::getId))
                .map(t -> new OverdueTaskView(
                        t.getId(),
                        ownedLists.get(t.getListId()).getName(),
                        t.getTitle(),
                        t.getPriority(),
                        t.getDueDate()))
                .toList();
    }

    private Task requireOwnedTaskEntity(long taskId) {
        Map<Long, TaskList> ownedLists = taskListService.getOwnedListsMap();
        Task task = tasks.get(taskId);
        if (task == null || !ownedLists.containsKey(task.getListId())) {
            throw new NotFoundException();
        }
        return task;
    }

    private String validateTitle(String rawTitle) {
        if (rawTitle == null) {
            throw new ValidationException("عنوان کار باید بین ۱ تا ۸۰ نویسه باشد.");
        }
        String trimmed = rawTitle.trim();
        if (trimmed.length() < MIN_TITLE_LENGTH || trimmed.length() > MAX_TITLE_LENGTH) {
            throw new ValidationException("عنوان کار پس از حذف فاصله‌های ابتدا و انتها باید بین ۱ تا ۸۰ نویسه باشد.");
        }
        return trimmed;
    }

    private DueDate parseAndValidateDueDate(String rawDueDate) {
        DueDate dueDate = DueDate.parseOptional(rawDueDate);
        if (dueDate != null && !dueDate.isValidForCreation(LocalDate.now(clock))) {
            throw new ValidationException("مهلت باید یک تاریخ معتبر میلادی از امروز به بعد باشد.");
        }
        return dueDate;
    }
}
