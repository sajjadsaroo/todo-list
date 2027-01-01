package ir.aut.todo.service;

import ir.aut.todo.domain.exception.BusinessRuleException;
import ir.aut.todo.domain.exception.NotFoundException;
import ir.aut.todo.domain.exception.ValidationException;
import ir.aut.todo.domain.model.DueDate;
import ir.aut.todo.domain.model.OverdueTaskView;
import ir.aut.todo.domain.model.Priority;
import ir.aut.todo.domain.model.Task;
import ir.aut.todo.domain.model.TaskList;
import ir.aut.todo.domain.model.TaskStatus;
import ir.aut.todo.domain.model.User;
import ir.aut.todo.repository.TaskListRepository;
import ir.aut.todo.repository.TaskRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Default implementation of {@link TaskService} using constructor injection.
 */
public class DefaultTaskService implements TaskService {
    private static final int MIN_TITLE_LENGTH = 1;
    private static final int MAX_TITLE_LENGTH = 80;

    private final TaskRepository taskRepository;
    private final TaskListRepository taskListRepository;
    private final SessionManager sessionManager;
    private final Clock clock;

    public DefaultTaskService(TaskRepository taskRepository,
                              TaskListRepository taskListRepository,
                              SessionManager sessionManager,
                              Clock clock) {
        this.taskRepository = Objects.requireNonNull(taskRepository, "taskRepository must not be null");
        this.taskListRepository = Objects.requireNonNull(taskListRepository, "taskListRepository must not be null");
        this.sessionManager = Objects.requireNonNull(sessionManager, "sessionManager must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Override
    public Task addTask(long listId, String rawTitle, String rawPriority, String rawDueDate) {
        TaskList list = requireOwnedList(listId);
        String title = validateTitle(rawTitle);
        Priority priority = Priority.parse(rawPriority);
        DueDate dueDate = parseAndValidateDueDate(rawDueDate);

        Task toCreate = new Task(null, list.getId(), title, priority, dueDate, TaskStatus.PENDING);
        return taskRepository.save(toCreate);
    }

    @Override
    public List<Task> getTasksOfList(long listId) {
        TaskList list = requireOwnedList(listId);
        return taskRepository.findByListId(list.getId());
    }

    @Override
    public Task editTask(long taskId, String rawTitle, String rawPriority, String rawDueDate) {
        Task task = requireOwnedTaskEntity(taskId);
        if (!task.isEditable()) {
            throw new BusinessRuleException("فقط کارهای انجام‌نشده قابل ویرایش هستند.");
        }

        // Strict atomic validation: validate every new value before mutating or persisting.
        String newTitle = validateTitle(rawTitle);
        Priority newPriority = Priority.parse(rawPriority);
        DueDate newDueDate = parseAndValidateDueDate(rawDueDate);

        task.edit(newTitle, newPriority, newDueDate);
        return taskRepository.save(task);
    }

    @Override
    public Task changeStatus(long taskId, String rawTargetStatus) {
        Task task = requireOwnedTaskEntity(taskId);
        TaskStatus targetStatus = TaskStatus.parse(rawTargetStatus);
        task.changeStatus(targetStatus);
        return taskRepository.save(task);
    }

    @Override
    public Task getOwnedTask(long taskId) {
        return requireOwnedTaskEntity(taskId);
    }

    @Override
    public void deleteTask(long taskId) {
        Task task = requireOwnedTaskEntity(taskId);
        taskRepository.deleteById(task.getId());
    }

    @Override
    public List<OverdueTaskView> getOverdueTasks() {
        User user = sessionManager.requireCurrentUser();
        List<TaskList> ownedLists = taskListRepository.findByOwnerId(user.getId());
        if (ownedLists.isEmpty()) {
            return List.of();
        }

        Map<Long, String> listNamesById = new LinkedHashMap<>();
        for (TaskList list : ownedLists) {
            listNamesById.put(list.getId(), list.getName());
        }

        LocalDate today = LocalDate.now(clock);
        return taskRepository.findByListIds(listNamesById.keySet()).stream()
                .filter(task -> task.isOverdue(today))
                .sorted(Comparator.comparing(Task::getDueDate).thenComparing(Task::getId))
                .map(task -> new OverdueTaskView(
                        task.getId(),
                        listNamesById.get(task.getListId()),
                        task.getTitle(),
                        task.getPriority(),
                        task.getDueDate()))
                .toList();
    }

    private TaskList requireOwnedList(long listId) {
        User user = sessionManager.requireCurrentUser();
        return taskListRepository.findById(listId)
                .filter(list -> list.isOwnedBy(user.getId()))
                .orElseThrow(NotFoundException::new);
    }

    private Task requireOwnedTaskEntity(long taskId) {
        User user = sessionManager.requireCurrentUser();
        Task task = taskRepository.findById(taskId).orElseThrow(NotFoundException::new);
        boolean ownsParentList = taskListRepository.findById(task.getListId())
                .filter(list -> list.isOwnedBy(user.getId()))
                .isPresent();
        if (!ownsParentList) {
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
