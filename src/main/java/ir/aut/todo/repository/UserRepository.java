package ir.aut.todo.repository;

import ir.aut.todo.domain.exception.DataAccessException;
import ir.aut.todo.domain.model.User;

import java.util.Optional;

/**
 * Persistence contract for {@link User} entities.
 *
 * <p><strong>Contract Guarantee:</strong> Every lookup method clearly distinguishes
 * an absent record (returns {@link Optional#empty()} or {@code false}) from a
 * storage/access failure (throws {@link DataAccessException}).</p>
 */
public interface UserRepository {

    /**
     * Persists a new user (assigning a unique ID if {@code user.getId()} is {@code null})
     * or updates an existing user with the same ID.
     *
     * @param user user entity to persist; must not be {@code null}
     * @return saved user snapshot with a non-null unique ID
     * @throws DataAccessException if {@code user} is {@code null} or storage fails
     */
    User save(User user) throws DataAccessException;

    /**
     * Finds a user by unique identifier.
     *
     * @param id user identifier; must not be {@code null}
     * @return {@link Optional} containing the user, or {@link Optional#empty()} if no user exists with that ID
     * @throws DataAccessException if {@code id} is {@code null} or storage fails (never for missing records)
     */
    Optional<User> findById(Long id) throws DataAccessException;

    /**
     * Finds a user by exact normalized username.
     *
     * @param username trimmed username; must not be {@code null} or blank
     * @return {@link Optional} containing the user, or {@link Optional#empty()} if no matching user exists
     * @throws DataAccessException if {@code username} is {@code null}/blank or storage fails
     */
    Optional<User> findByUsername(String username) throws DataAccessException;

    /**
     * Checks whether a user with the given normalized username already exists.
     *
     * @param username trimmed username; must not be {@code null} or blank
     * @return {@code true} if present, {@code false} if absent
     * @throws DataAccessException if {@code username} is {@code null}/blank or storage fails
     */
    boolean existsByUsername(String username) throws DataAccessException;
}
