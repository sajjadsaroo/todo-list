package ir.aut.todo.repository;

import ir.aut.todo.domain.exception.DataAccessException;
import ir.aut.todo.domain.model.Task;
import ir.aut.todo.domain.model.TaskStatus;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for {@link Task} entities.
 *
 * <p><strong>Contract Guarantee:</strong> Missing records or empty query matches
 * return {@link Optional#empty()}, an empty {@link List}, or {@code 0}. Only invalid
 * access arguments or underlying storage errors raise {@link DataAccessException}.</p>
 */
public interface TaskRepository {

    /**
     * Persists a new task (assigning a globally unique ID if {@code task.getId()} is {@code null})
     * or updates an existing task with the same ID.
     *
     * @param task task entity to persist; must not be {@code null}
     * @return defensive copy of the saved task with a non-null unique ID
     * @throws DataAccessException if {@code task} is {@code null} or storage fails
     */
    Task save(Task task) throws DataAccessException;

    /**
     * Finds a task by globally unique identifier.
     *
     * @param id task identifier; must not be {@code null}
     * @return {@link Optional} containing a defensive copy of the task, or {@link Optional#empty()} if absent
     * @throws DataAccessException if {@code id} is {@code null} or storage fails
     */
    Optional<Task> findById(Long id) throws DataAccessException;

    /**
     * Lists all tasks belonging to the specified list, sorted by ascending task ID.
     *
     * @param listId task list identifier; must not be {@code null}
     * @return immutable list of task copies; empty list if the list contains no tasks
     * @throws DataAccessException if {@code listId} is {@code null} or storage fails
     */
    List<Task> findByListId(Long listId) throws DataAccessException;

    /**
     * Lists all tasks whose {@code listId} is contained in {@code listIds}.
     *
     * @param listIds collection of list identifiers; must not be {@code null} (may be empty)
     * @return immutable list of matching task copies; empty list if {@code listIds} is empty or no tasks match
     * @throws DataAccessException if {@code listIds} is {@code null}, contains {@code null}, or storage fails
     */
    List<Task> findByListIds(Collection<Long> listIds) throws DataAccessException;

    /**
     * Counts all tasks (regardless of status) belonging to the given list.
     *
     * @param listId task list identifier; must not be {@code null}
     * @return number of tasks in that list ({@code >= 0})
     * @throws DataAccessException if {@code listId} is {@code null} or storage fails
     */
    long countByListId(Long listId) throws DataAccessException;

    /**
     * Counts tasks in the given list matching the specified status.
     *
     * @param listId task list identifier; must not be {@code null}
     * @param status target status; must not be {@code null}
     * @return number of matching tasks ({@code >= 0})
     * @throws DataAccessException if {@code listId} or {@code status} is {@code null}, or storage fails
     */
    long countByListIdAndStatus(Long listId, TaskStatus status) throws DataAccessException;

    /**
     * Deletes a task by its unique identifier.
     *
     * @param id task identifier; must not be {@code null}
     * @return {@code true} if removed, {@code false} if no task existed with that ID
     * @throws DataAccessException if {@code id} is {@code null} or storage fails
     */
    boolean deleteById(Long id) throws DataAccessException;
}
