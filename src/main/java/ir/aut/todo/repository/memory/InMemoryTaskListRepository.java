package ir.aut.todo.repository.memory;

import ir.aut.todo.domain.exception.DataAccessException;
import ir.aut.todo.domain.model.TaskList;
import ir.aut.todo.repository.TaskListRepository;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory implementation of {@link TaskListRepository}.
 */
public class InMemoryTaskListRepository implements TaskListRepository {
    private final Map<Long, TaskList> store = new LinkedHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    @Override
    public TaskList save(TaskList list) throws DataAccessException {
        if (list == null) {
            throw new DataAccessException("فهرست برای ذخیره‌سازی نمی‌تواند null باشد.");
        }
        long id = list.getId() == null ? idSequence.getAndIncrement() : list.getId();
        TaskList saved = new TaskList(id, list.getOwnerId(), list.getName());
        store.put(id, saved);
        return copy(saved);
    }

    @Override
    public Optional<TaskList> findById(Long id) throws DataAccessException {
        if (id == null) {
            throw new DataAccessException("شناسه فهرست برای جست‌وجو نمی‌تواند null باشد.");
        }
        return Optional.ofNullable(store.get(id)).map(this::copy);
    }

    @Override
    public List<TaskList> findByOwnerId(Long ownerId) throws DataAccessException {
        if (ownerId == null) {
            throw new DataAccessException("شناسه مالک برای جست‌وجوی فهرست‌ها نمی‌تواند null باشد.");
        }
        return store.values().stream()
                .filter(l -> l.getOwnerId().equals(ownerId))
                .sorted(Comparator.comparing(TaskList::getId))
                .map(this::copy)
                .toList();
    }

    @Override
    public Optional<TaskList> findByOwnerIdAndName(Long ownerId, String name) throws DataAccessException {
        if (ownerId == null) {
            throw new DataAccessException("شناسه مالک برای جست‌وجوی فهرست نمی‌تواند null باشد.");
        }
        if (name == null || name.isBlank()) {
            throw new DataAccessException("نام فهرست برای جست‌وجو نمی‌تواند خالی باشد.");
        }
        return store.values().stream()
                .filter(l -> l.getOwnerId().equals(ownerId) && l.getName().equals(name))
                .findFirst()
                .map(this::copy);
    }

    @Override
    public boolean deleteById(Long id) throws DataAccessException {
        if (id == null) {
            throw new DataAccessException("شناسه فهرست برای حذف نمی‌تواند null باشد.");
        }
        return store.remove(id) != null;
    }

    private TaskList copy(TaskList list) {
        return new TaskList(list.getId(), list.getOwnerId(), list.getName());
    }
}
