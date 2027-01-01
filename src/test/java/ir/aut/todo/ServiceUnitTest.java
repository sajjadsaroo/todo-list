package ir.aut.todo;

import ir.aut.todo.domain.exception.DataAccessException;
import ir.aut.todo.domain.model.User;
import ir.aut.todo.repository.UserRepository;
import ir.aut.todo.security.PasswordEncoder;
import ir.aut.todo.service.AuthService;
import ir.aut.todo.service.DefaultAuthService;
import ir.aut.todo.service.InMemorySessionManager;
import ir.aut.todo.service.SessionManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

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
}
