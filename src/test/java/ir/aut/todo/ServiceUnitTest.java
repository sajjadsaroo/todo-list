package ir.aut.todo;

import ir.aut.todo.domain.exception.DataAccessException;
import ir.aut.todo.domain.model.Task;
import ir.aut.todo.domain.model.TaskList;
import ir.aut.todo.domain.model.TaskStatus;
import ir.aut.todo.domain.model.User;
import ir.aut.todo.repository.TaskListRepository;
import ir.aut.todo.repository.TaskRepository;
import ir.aut.todo.repository.UserRepository;
import ir.aut.todo.repository.memory.InMemoryTaskListRepository;
import ir.aut.todo.repository.memory.InMemoryTaskRepository;
import ir.aut.todo.security.PasswordEncoder;
import ir.aut.todo.service.AuthService;
import ir.aut.todo.service.DefaultAuthService;
import ir.aut.todo.service.DefaultTaskListService;
import ir.aut.todo.service.DefaultTaskService;
import ir.aut.todo.service.InMemorySessionManager;
import ir.aut.todo.service.SessionManager;
import ir.aut.todo.service.TaskListService;
import ir.aut.todo.service.TaskService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServiceUnitTest {

    @Test
    @DisplayName("DefaultAuthService propagates DataAccessException distinctly from missing user")
    void authServicePropagatesDataAccessError() {
        UserRepository failingRepo = new UserRepository() {
            @Override
            public User save(User user) {
                throw new DataAccessException("storage unavailable");
            }

            @Override
            public Optional<User> findById(Long id) {
                throw new DataAccessException("storage unavailable");
            }

            @Override
            public Optional<User> findByUsername(String username) {
                throw new DataAccessException("storage unavailable");
            }

            @Override
            public boolean existsByUsername(String username) {
                throw new DataAccessException("storage unavailable");
            }
        };

        PasswordEncoder stubEncoder = new PasswordEncoder() {
            @Override
            public String encode(String rawPassword) {
                return "stub:" + rawPassword;
            }

            @Override
            public boolean matches(String rawPassword, String encodedPassword) {
                return encodedPassword.equals("stub:" + rawPassword);
            }
        };

        SessionManager session = new InMemorySessionManager();
        AuthService authService = new DefaultAuthService(failingRepo, stubEncoder, session);

        DataAccessException ex = assertThrows(DataAccessException.class,
                () -> authService.login("sajjad", "Password123"));
        assertEquals("storage unavailable", ex.getMessage());
        assertTrue(session.getCurrentUser().isEmpty());
    }

    @Test
    @DisplayName("DefaultTaskListService propagates DataAccessException from TaskListRepository")
    void taskListServicePropagatesDataAccessError() {
        TaskListRepository failingListRepo = new TaskListRepository() {
            @Override
            public TaskList save(TaskList list) {
                throw new DataAccessException("list storage down");
            }

            @Override
            public Optional<TaskList> findById(Long id) {
                throw new DataAccessException("list storage down");
            }

            @Override
            public List<TaskList> findByOwnerId(Long ownerId) {
                throw new DataAccessException("list storage down");
            }

            @Override
            public Optional<TaskList> findByOwnerIdAndName(Long ownerId, String name) {
                throw new DataAccessException("list storage down");
            }

            @Override
            public boolean deleteById(Long id) {
                throw new DataAccessException("list storage down");
            }
        };

        SessionManager session = new InMemorySessionManager();
        session.startSession(new User(1L, "sajjad", "hash"));
        TaskListService service = new DefaultTaskListService(failingListRepo, new InMemoryTaskRepository(), session);

        DataAccessException ex = assertThrows(DataAccessException.class, service::getMyLists);
        assertEquals("list storage down", ex.getMessage());
    }

    @Test
    @DisplayName("DefaultTaskService propagates DataAccessException from TaskRepository")
    void taskServicePropagatesDataAccessError() {
        TaskRepository failingTaskRepo = new TaskRepository() {
            @Override
            public Task save(Task task) {
                throw new DataAccessException("task storage down");
            }

            @Override
            public Optional<Task> findById(Long id) {
                throw new DataAccessException("task storage down");
            }

            @Override
            public List<Task> findByListId(Long listId) {
                throw new DataAccessException("task storage down");
            }

            @Override
            public List<Task> findByListIds(Collection<Long> listIds) {
                throw new DataAccessException("task storage down");
            }

            @Override
            public long countByListId(Long listId) {
                throw new DataAccessException("task storage down");
            }

            @Override
            public long countByListIdAndStatus(Long listId, TaskStatus status) {
                throw new DataAccessException("task storage down");
            }

            @Override
            public boolean deleteById(Long id) {
                throw new DataAccessException("task storage down");
            }
        };

        SessionManager session = new InMemorySessionManager();
        session.startSession(new User(1L, "sajjad", "hash"));
        TaskListRepository listRepo = new InMemoryTaskListRepository();
        Clock clock = Clock.fixed(Instant.parse("2027-01-10T00:00:00Z"), ZoneOffset.UTC);
        TaskService service = new DefaultTaskService(failingTaskRepo, listRepo, session, clock);

        DataAccessException ex = assertThrows(DataAccessException.class, () -> service.getOwnedTask(1L));
        assertEquals("task storage down", ex.getMessage());
    }
}
