package ir.aut.todo.service;

import ir.aut.todo.domain.exception.BusinessRuleException;
import ir.aut.todo.domain.exception.NotFoundException;
import ir.aut.todo.domain.exception.ValidationException;
import ir.aut.todo.domain.model.TaskList;
import ir.aut.todo.domain.model.TaskListSummary;
import ir.aut.todo.domain.model.TaskStatus;
import ir.aut.todo.domain.model.User;
import ir.aut.todo.repository.TaskListRepository;
import ir.aut.todo.repository.TaskRepository;

import java.util.List;
import java.util.Objects;

/**
 * Default implementation of {@link TaskListService} using constructor injection.
 */
public class DefaultTaskListService implements TaskListService {
    private static final int MIN_LIST_NAME_LENGTH = 1;
    private static final int MAX_LIST_NAME_LENGTH = 40;

    private final TaskListRepository taskListRepository;
    private final TaskRepository taskRepository;
    private final SessionManager sessionManager;

    public DefaultTaskListService(TaskListRepository taskListRepository,
                                  TaskRepository taskRepository,
                                  SessionManager sessionManager) {
        this.taskListRepository = Objects.requireNonNull(taskListRepository, "taskListRepository must not be null");
        this.taskRepository = Objects.requireNonNull(taskRepository, "taskRepository must not be null");
        this.sessionManager = Objects.requireNonNull(sessionManager, "sessionManager must not be null");
    }

    @Override
    public TaskList createList(String rawName) {
        User user = sessionManager.requireCurrentUser();
        String name = validateName(rawName);

        if (taskListRepository.findByOwnerIdAndName(user.getId(), name).isPresent()) {
            throw new BusinessRuleException("فهرستی با این نام قبلاً ایجاد شده است.");
        }

        TaskList toCreate = new TaskList(null, user.getId(), name);
        return taskListRepository.save(toCreate);
    }

    @Override
    public List<TaskListSummary> getMyLists() {
        User user = sessionManager.requireCurrentUser();
        return taskListRepository.findByOwnerId(user.getId()).stream()
                .map(list -> new TaskListSummary(
                        list.getId(),
                        list.getName(),
                        taskRepository.countByListIdAndStatus(list.getId(), TaskStatus.PENDING)))
                .toList();
    }

    @Override
    public void deleteList(long listId) {
        User user = sessionManager.requireCurrentUser();
        TaskList list = taskListRepository.findById(listId)
                .filter(existing -> existing.isOwnedBy(user.getId()))
                .orElseThrow(NotFoundException::new);

        long totalTasks = taskRepository.countByListId(list.getId());
        if (totalTasks > 0) {
            long doneTasks = taskRepository.countByListIdAndStatus(list.getId(), TaskStatus.DONE);
            if (doneTasks == totalTasks) {
                throw new BusinessRuleException(
                        "امکان حذف فهرست وجود ندارد؛ این فهرست دارای " + totalTasks
                                + " کار انجام‌شده است و فقط فهرست خالی قابل حذف است.");
            }
            throw new BusinessRuleException(
                    "امکان حذف فهرست وجود ندارد؛ این فهرست دارای " + totalTasks
                            + " کار است و فقط فهرست خالی قابل حذف است.");
        }

        taskListRepository.deleteById(list.getId());
    }

    private String validateName(String rawName) {
        if (rawName == null) {
            throw new ValidationException("نام فهرست باید بین ۱ تا ۴۰ نویسه باشد.");
        }
        String trimmed = rawName.trim();
        if (trimmed.length() < MIN_LIST_NAME_LENGTH || trimmed.length() > MAX_LIST_NAME_LENGTH) {
            throw new ValidationException("نام فهرست پس از حذف فاصله‌های ابتدا و انتها باید بین ۱ تا ۴۰ نویسه باشد.");
        }
        return trimmed;
    }
}
