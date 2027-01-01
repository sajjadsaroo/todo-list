package ir.aut.todo.domain.model;

public record OverdueTaskView(long taskId, String listName, String title, Priority priority, DueDate dueDate) {
}
