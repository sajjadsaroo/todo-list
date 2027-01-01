package ir.aut.todo.service;

import ir.aut.todo.domain.model.TaskList;
import ir.aut.todo.domain.model.TaskListSummary;

import java.util.List;

public interface TaskListService {
    TaskList createList(String rawName);

    List<TaskListSummary> getMyLists();

    void deleteList(long listId);
}
