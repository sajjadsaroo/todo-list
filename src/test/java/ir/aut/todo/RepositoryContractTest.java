package ir.aut.todo;

import ir.aut.todo.domain.exception.DataAccessException;
import ir.aut.todo.domain.model.Priority;
import ir.aut.todo.domain.model.Task;
import ir.aut.todo.domain.model.TaskList;
import ir.aut.todo.domain.model.TaskStatus;
import ir.aut.todo.domain.model.User;
import ir.aut.todo.repository.TaskListRepository;
import ir.aut.todo.repository.TaskRepository;
import ir.aut.todo.repository.UserRepository;
import ir.aut.todo.repository.memory.InMemoryTaskListRepository;
import ir.aut.todo.repository.memory.InMemoryTaskRepository;
import ir.aut.todo.repository.memory.InMemoryUserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepositoryContractTest {

    @Test
    @DisplayName("UserRepository distinguishes empty search results from DataAccessException")
    void userRepositoryContract() {
        UserRepository repo = new InMemoryUserRepository();

        // Empty results do NOT throw exceptions.
        assertEquals(Optional.empty(), repo.findById(404L));
        assertEquals(Optional.empty(), repo.findByUsername("missing"));
        assertFalse(repo.existsByUsername("missing"));

        // Invalid access arguments throw DataAccessException.
        assertThrows(DataAccessException.class, () -> repo.save(null));
        assertThrows(DataAccessException.class, () -> repo.findById(null));
        assertThrows(DataAccessException.class, () -> repo.findByUsername(null));
        assertThrows(DataAccessException.class, () -> repo.findByUsername("   "));
        assertThrows(DataAccessException.class, () -> repo.existsByUsername(""));

        User saved = repo.save(new User(null, "sajjad", "hashed"));
        assertTrue(saved.getId() != null && saved.getId() > 0);
        assertTrue(repo.findByUsername("sajjad").isPresent());
        assertTrue(repo.existsByUsername("sajjad"));
    }

    @Test
    @DisplayName("TaskListRepository distinguishes empty search results from DataAccessException")
    void taskListRepositoryContract() {
        TaskListRepository repo = new InMemoryTaskListRepository();

        assertEquals(Optional.empty(), repo.findById(100L));
        assertTrue(repo.findByOwnerId(1L).isEmpty());
        assertEquals(Optional.empty(), repo.findByOwnerIdAndName(1L, "none"));
        assertFalse(repo.deleteById(100L));

        assertThrows(DataAccessException.class, () -> repo.save(null));
        assertThrows(DataAccessException.class, () -> repo.findById(null));
        assertThrows(DataAccessException.class, () -> repo.findByOwnerId(null));
        assertThrows(DataAccessException.class, () -> repo.findByOwnerIdAndName(null, "work"));
        assertThrows(DataAccessException.class, () -> repo.findByOwnerIdAndName(1L, " "));
        assertThrows(DataAccessException.class, () -> repo.deleteById(null));

        TaskList saved = repo.save(new TaskList(null, 1L, "work"));
        assertEquals(1, repo.findByOwnerId(1L).size());
        assertTrue(repo.findByOwnerIdAndName(1L, "work").isPresent());
        assertTrue(repo.deleteById(saved.getId()));
        assertFalse(repo.deleteById(saved.getId()));
    }

    @Test
    @DisplayName("TaskRepository distinguishes empty results from DataAccessException and returns defensive copies")
    void taskRepositoryContractAndDefensiveCopies() {
        TaskRepository repo = new InMemoryTaskRepository();

        assertEquals(Optional.empty(), repo.findById(99L));
        assertTrue(repo.findByListId(1L).isEmpty());
        assertTrue(repo.findByListIds(List.of()).isEmpty());
        assertEquals(0L, repo.countByListId(1L));
        assertEquals(0L, repo.countByListIdAndStatus(1L, TaskStatus.PENDING));
        assertFalse(repo.deleteById(99L));

        assertThrows(DataAccessException.class, () -> repo.save(null));
        assertThrows(DataAccessException.class, () -> repo.findById(null));
        assertThrows(DataAccessException.class, () -> repo.findByListId(null));
        assertThrows(DataAccessException.class, () -> repo.findByListIds(null));
        assertThrows(DataAccessException.class, () -> repo.findByListIds(Arrays.asList(1L, null)));
        assertThrows(DataAccessException.class, () -> repo.countByListId(null));
        assertThrows(DataAccessException.class, () -> repo.countByListIdAndStatus(null, TaskStatus.PENDING));
        assertThrows(DataAccessException.class, () -> repo.countByListIdAndStatus(1L, null));
        assertThrows(DataAccessException.class, () -> repo.deleteById(null));

        Task saved = repo.save(new Task(null, 10L, "Original", Priority.LOW, null, TaskStatus.PENDING));
        // Mutating the returned copy must NOT alter persisted repository state.
        saved.edit("Mutated", Priority.HIGH, null);
        assertEquals("Original", repo.findById(saved.getId()).orElseThrow().getTitle());
        assertEquals(Priority.LOW, repo.findById(saved.getId()).orElseThrow().getPriority());
    }
}
