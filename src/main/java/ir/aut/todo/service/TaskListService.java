package ir.aut.todo.service;

import ir.aut.todo.exception.BusinessRuleException;
import ir.aut.todo.exception.NotFoundException;
import ir.aut.todo.exception.ValidationException;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.model.TaskListSummary;
import ir.aut.todo.model.TaskStatus;
import ir.aut.todo.model.User;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Initial in-memory task list service (Stage 2).
 */
public class TaskListService {
    private static final int MIN_LIST_NAME_LENGTH = 1;
    private static final int MAX_LIST_NAME_LENGTH = 40;

    private final AuthService authService;
    private final Map<Long, TaskList> lists = new LinkedHashMap<>();
    private final Map<Long, Task> sharedTasks;
    private final AtomicLong idSequence = new AtomicLong(1);

    public TaskListService(AuthService authService, Map<Long, Task> sharedTasks) {
        this.authService = authService;
        this.sharedTasks = sharedTasks;
    }

    public TaskList createList(String rawName) {
        User user = authService.requireCurrentUser();
        String name = validateName(rawName);

        boolean duplicate = lists.values().stream()
                .anyMatch(l -> l.isOwnedBy(user.getId()) && l.getName().equals(name));
        if (duplicate) {
            throw new BusinessRuleException("فهرستی با این نام قبلاً ایجاد شده است.");
        }

        long id = idSequence.getAndIncrement();
        TaskList list = new TaskList(id, user.getId(), name);
        lists.put(id, list);
        return list;
    }

    public List<TaskListSummary> getMyLists() {
        User user = authService.requireCurrentUser();
        return lists.values().stream()
                .filter(l -> l.isOwnedBy(user.getId()))
                .sorted(Comparator.comparing(TaskList::getId))
                .map(list -> new TaskListSummary(list.getId(), list.getName(), countPending(list.getId())))
                .toList();
    }

    public void deleteList(long listId) {
        TaskList list = requireOwnedList(listId);
        long totalTasks = sharedTasks.values().stream()
                .filter(t -> t.getListId().equals(list.getId()))
                .count();

        if (totalTasks > 0) {
            long doneTasks = sharedTasks.values().stream()
                    .filter(t -> t.getListId().equals(list.getId()) && t.getStatus() == TaskStatus.DONE)
                    .count();
            if (doneTasks == totalTasks) {
                throw new BusinessRuleException(
                        "امکان حذف فهرست وجود ندارد؛ این فهرست دارای " + totalTasks
                                + " کار انجام‌شده است و فقط فهرست خالی قابل حذف است.");
            }
            throw new BusinessRuleException(
                    "امکان حذف فهرست وجود ندارد؛ این فهرست دارای " + totalTasks
                            + " کار است و فقط فهرست خالی قابل حذف است.");
        }

        lists.remove(list.getId());
    }

    public TaskList requireOwnedList(long listId) {
        User user = authService.requireCurrentUser();
        TaskList list = lists.get(listId);
        if (list == null || !list.isOwnedBy(user.getId())) {
            throw new NotFoundException();
        }
        return list;
    }

    public Map<Long, TaskList> getOwnedListsMap() {
        User user = authService.requireCurrentUser();
        Map<Long, TaskList> result = new LinkedHashMap<>();
        for (TaskList list : lists.values()) {
            if (list.isOwnedBy(user.getId())) {
                result.put(list.getId(), list);
            }
        }
        return result;
    }

    private long countPending(long listId) {
        return sharedTasks.values().stream()
                .filter(t -> t.getListId().equals(listId) && t.getStatus() == TaskStatus.PENDING)
                .count();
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
