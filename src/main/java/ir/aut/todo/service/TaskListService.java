package ir.aut.todo.service;

import ir.aut.todo.domain.model.TaskList;
import ir.aut.todo.domain.model.TaskListSummary;

import java.util.List;

/**
 * Application service contract for task list management (US4-US6).
 */
public interface TaskListService {
    TaskList createList(String rawName);

    List<TaskListSummary> getMyLists();

    void deleteList(long listId);
}
