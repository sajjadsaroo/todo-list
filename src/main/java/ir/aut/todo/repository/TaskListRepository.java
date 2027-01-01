package ir.aut.todo.repository;

import ir.aut.todo.domain.exception.DataAccessException;
import ir.aut.todo.domain.model.TaskList;

import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for {@link TaskList} entities.
 *
 * <p><strong>Contract Guarantee:</strong> Empty search results always return
 * {@link Optional#empty()} or an empty {@link List}, whereas invalid repository
 * arguments or underlying storage faults throw {@link DataAccessException}.</p>
 */
public interface TaskListRepository {

    /**
     * Persists a new task list (assigning a unique ID if {@code list.getId()} is {@code null})
     * or updates an existing task list with the same ID.
     *
     * @param list task list entity to persist; must not be {@code null}
     * @return saved task list snapshot with a non-null unique ID
     * @throws DataAccessException if {@code list} is {@code null} or storage fails
     */
    TaskList save(TaskList list) throws DataAccessException;

    /**
     * Finds a task list by unique identifier.
     *
     * @param id task list identifier; must not be {@code null}
     * @return {@link Optional} containing the list, or {@link Optional#empty()} if no list exists with that ID
     * @throws DataAccessException if {@code id} is {@code null} or storage fails
     */
    Optional<TaskList> findById(Long id) throws DataAccessException;

    /**
     * Returns all task lists owned by the specified user, ordered by ascending ID.
     *
     * @param ownerId owning user identifier; must not be {@code null}
     * @return immutable list of matching task lists; empty list if the user owns no lists
     * @throws DataAccessException if {@code ownerId} is {@code null} or storage fails
     */
    List<TaskList> findByOwnerId(Long ownerId) throws DataAccessException;

    /**
     * Finds a task list belonging to a user with the exact trimmed name.
     *
     * @param ownerId owning user identifier; must not be {@code null}
     * @param name    trimmed list name; must not be {@code null} or blank
     * @return {@link Optional} containing the list, or {@link Optional#empty()} if no match exists
     * @throws DataAccessException if {@code ownerId} is {@code null}, {@code name} is {@code null}/blank, or storage fails
     */
    Optional<TaskList> findByOwnerIdAndName(Long ownerId, String name) throws DataAccessException;

    /**
     * Deletes a task list by its unique identifier.
     *
     * @param id task list identifier; must not be {@code null}
     * @return {@code true} if a record was removed, {@code false} if no record existed with that ID
     * @throws DataAccessException if {@code id} is {@code null} or storage fails
     */
    boolean deleteById(Long id) throws DataAccessException;
}
