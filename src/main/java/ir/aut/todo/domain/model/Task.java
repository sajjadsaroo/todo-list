package ir.aut.todo.domain.model;

import ir.aut.todo.domain.exception.BusinessRuleException;

import java.time.LocalDate;
import java.util.Objects;

public class Task {
    private final Long id;
    private final Long listId;
    private String title;
    private Priority priority;
    private DueDate dueDate;
    private TaskStatus status;

    public Task(Long id, Long listId, String title, Priority priority, DueDate dueDate, TaskStatus status) {
        this.id = id;
        this.listId = Objects.requireNonNull(listId, "listId must not be null");
        this.title = Objects.requireNonNull(title, "title must not be null");
        this.priority = Objects.requireNonNull(priority, "priority must not be null");
        this.dueDate = dueDate;
        this.status = status == null ? TaskStatus.PENDING : status;
    }

    public Long getId() {
        return id;
    }

    public Long getListId() {
        return listId;
    }

    public String getTitle() {
        return title;
    }

    public Priority getPriority() {
        return priority;
    }

    public DueDate getDueDate() {
        return dueDate;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public boolean isEditable() {
        return status == TaskStatus.PENDING;
    }

    public boolean isOverdue(LocalDate today) {
        Objects.requireNonNull(today, "today must not be null");
        return status == TaskStatus.PENDING && dueDate != null && dueDate.isBefore(today);
    }

    public void edit(String newTitle, Priority newPriority, DueDate newDueDate) {
        if (!isEditable()) {
            throw new BusinessRuleException("فقط کارهای انجام‌نشده قابل ویرایش هستند.");
        }
        this.title = Objects.requireNonNull(newTitle, "newTitle must not be null");
        this.priority = Objects.requireNonNull(newPriority, "newPriority must not be null");
        this.dueDate = newDueDate;
    }

    public void changeStatus(TaskStatus targetStatus) {
        Objects.requireNonNull(targetStatus, "targetStatus must not be null");
        if (this.status == targetStatus) {
            throw new BusinessRuleException("کار هم‌اکنون در وضعیت «" + status.getLabel() + "» قرار دارد.");
        }
        this.status = targetStatus;
    }

    public Task copy() {
        return new Task(id, listId, title, priority, dueDate, status);
    }
}
