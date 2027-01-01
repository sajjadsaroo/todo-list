package ir.aut.todo.service;

import ir.aut.todo.domain.model.OverdueTaskView;
import ir.aut.todo.domain.model.Task;

import java.util.List;

/**
 * Application service contract for task management and overdue queries (US7-US12).
 */
public interface TaskService {
    Task addTask(long listId, String rawTitle, String rawPriority, String rawDueDate);

    List<Task> getTasksOfList(long listId);

    Task editTask(long taskId, String rawTitle, String rawPriority, String rawDueDate);

    Task changeStatus(long taskId, String rawTargetStatus);

    Task getOwnedTask(long taskId);

    void deleteTask(long taskId);

    List<OverdueTaskView> getOverdueTasks();
}
