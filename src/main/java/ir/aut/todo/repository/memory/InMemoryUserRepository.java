package ir.aut.todo.repository.memory;

import ir.aut.todo.domain.exception.DataAccessException;
import ir.aut.todo.domain.model.User;
import ir.aut.todo.repository.UserRepository;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory implementation of {@link UserRepository}.
 */
public class InMemoryUserRepository implements UserRepository {
    private final Map<Long, User> store = new LinkedHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    @Override
    public User save(User user) throws DataAccessException {
        if (user == null) {
            throw new DataAccessException("کاربر برای ذخیره‌سازی نمی‌تواند null باشد.");
        }
        long id = user.getId() == null ? idSequence.getAndIncrement() : user.getId();
        User saved = new User(id, user.getUsername(), user.getPasswordHash());
        store.put(id, saved);
        return copy(saved);
    }

    @Override
    public Optional<User> findById(Long id) throws DataAccessException {
        if (id == null) {
            throw new DataAccessException("شناسه کاربر برای جست‌وجو نمی‌تواند null باشد.");
        }
        return Optional.ofNullable(store.get(id)).map(this::copy);
    }

    @Override
    public Optional<User> findByUsername(String username) throws DataAccessException {
        if (username == null || username.isBlank()) {
            throw new DataAccessException("نام کاربری برای جست‌وجو نمی‌تواند خالی باشد.");
        }
        return store.values().stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst()
                .map(this::copy);
    }

    @Override
    public boolean existsByUsername(String username) throws DataAccessException {
        return findByUsername(username).isPresent();
    }

    private User copy(User user) {
        return new User(user.getId(), user.getUsername(), user.getPasswordHash());
    }
}
