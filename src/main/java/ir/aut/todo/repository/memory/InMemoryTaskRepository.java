package ir.aut.todo.repository.memory;

import ir.aut.todo.domain.exception.DataAccessException;
import ir.aut.todo.domain.model.Task;
import ir.aut.todo.domain.model.TaskStatus;
import ir.aut.todo.repository.TaskRepository;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.HashSet;

/**
 * In-memory implementation of {@link TaskRepository}.
 * Stores defensive copies so external mutation cannot bypass repository persistence.
 */
public class InMemoryTaskRepository implements TaskRepository {
    private final Map<Long, Task> store = new LinkedHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    @Override
    public Task save(Task task) throws DataAccessException {
        if (task == null) {
            throw new DataAccessException("کار برای ذخیره‌سازی نمی‌تواند null باشد.");
        }
        long id = task.getId() == null ? idSequence.getAndIncrement() : task.getId();
        Task saved = new Task(id, task.getListId(), task.getTitle(), task.getPriority(), task.getDueDate(), task.getStatus());
        store.put(id, saved);
        return saved.copy();
    }

    @Override
    public Optional<Task> findById(Long id) throws DataAccessException {
        if (id == null) {
            throw new DataAccessException("شناسه کار برای جست‌وجو نمی‌تواند null باشد.");
        }
        return Optional.ofNullable(store.get(id)).map(Task::copy);
    }

    @Override
    public List<Task> findByListId(Long listId) throws DataAccessException {
        if (listId == null) {
            throw new DataAccessException("شناسه فهرست برای جست‌وجوی کارها نمی‌تواند null باشد.");
        }
        return store.values().stream()
                .filter(t -> t.getListId().equals(listId))
                .sorted(Comparator.comparing(Task::getId))
                .map(Task::copy)
                .toList();
    }

    @Override
    public List<Task> findByListIds(Collection<Long> listIds) throws DataAccessException {
        if (listIds == null) {
            throw new DataAccessException("مجموعه شناسه‌های فهرست نمی‌تواند null باشد.");
        }
        Set<Long> idSet = new HashSet<>();
        for (Long id : listIds) {
            if (id == null) {
                throw new DataAccessException("مجموعه شناسه‌های فهرست نباید شامل مقدار null باشد.");
            }
            idSet.add(id);
        }
        if (idSet.isEmpty()) {
            return List.of();
        }
        return store.values().stream()
                .filter(t -> idSet.contains(t.getListId()))
                .sorted(Comparator.comparing(Task::getId))
                .map(Task::copy)
                .toList();
    }

    @Override
    public long countByListId(Long listId) throws DataAccessException {
        if (listId == null) {
            throw new DataAccessException("شناسه فهرست برای شمارش کارها نمی‌تواند null باشد.");
        }
        return store.values().stream()
                .filter(t -> t.getListId().equals(listId))
                .count();
    }

    @Override
    public long countByListIdAndStatus(Long listId, TaskStatus status) throws DataAccessException {
        if (listId == null || status == null) {
            throw new DataAccessException("شناسه فهرست و وضعیت برای شمارش کارها نمی‌توانند null باشند.");
        }
        return store.values().stream()
                .filter(t -> t.getListId().equals(listId) && t.getStatus() == status)
                .count();
    }

    @Override
    public boolean deleteById(Long id) throws DataAccessException {
        if (id == null) {
            throw new DataAccessException("شناسه کار برای حذف نمی‌تواند null باشد.");
        }
        return store.remove(id) != null;
    }
}
