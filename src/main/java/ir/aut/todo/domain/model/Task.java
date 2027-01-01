package ir.aut.todo.domain.model;

import ir.aut.todo.domain.exception.BusinessRuleException;
import ir.aut.todo.domain.exception.ValidationException;

import java.time.LocalDate;
import java.util.Objects;

public class Task {
    public static final int MIN_TITLE_LENGTH = 1;
    public static final int MAX_TITLE_LENGTH = 80;

    private final Long id;
    private final Long listId;
    private String title;
    private Priority priority;
    private DueDate dueDate;
    private TaskStatus status;

    public Task(Long id, Long listId, String title, Priority priority, DueDate dueDate, TaskStatus status) {
        this.id = id;
        this.listId = Objects.requireNonNull(listId, "listId must not be null");
        this.title = validateTitle(title);
        this.priority = Objects.requireNonNull(priority, "priority must not be null");
        this.dueDate = dueDate;
        this.status = status == null ? TaskStatus.PENDING : status;
    }

    public static String validateTitle(String rawTitle) {
        if (rawTitle == null) {
            throw new ValidationException("عنوان کار باید بین ۱ تا ۸۰ نویسه باشد.");
        }
        String trimmed = rawTitle.trim();
        if (trimmed.length() < MIN_TITLE_LENGTH || trimmed.length() > MAX_TITLE_LENGTH) {
            throw new ValidationException("عنوان کار پس از حذف فاصله‌های ابتدا و انتها باید بین ۱ تا ۸۰ نویسه باشد.");
        }
        return trimmed;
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
        // Validate all invariants before mutating any field to preserve atomicity.
        String validatedTitle = validateTitle(newTitle);
        Priority validatedPriority = Objects.requireNonNull(newPriority, "newPriority must not be null");
        this.title = validatedTitle;
        this.priority = validatedPriority;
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
