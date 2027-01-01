package ir.aut.todo.service;

import ir.aut.todo.domain.exception.BusinessRuleException;
import ir.aut.todo.domain.exception.ValidationException;
import ir.aut.todo.domain.model.User;
import ir.aut.todo.repository.UserRepository;
import ir.aut.todo.security.PasswordEncoder;

import java.util.Objects;
import java.util.Optional;

/**
 * Default implementation of {@link AuthService} using constructor injection.
 */
public class DefaultAuthService implements AuthService {
    private static final int MIN_PASSWORD_LENGTH = 8;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SessionManager sessionManager;

    public DefaultAuthService(UserRepository userRepository,
                              PasswordEncoder passwordEncoder,
                              SessionManager sessionManager) {
        this.userRepository = Objects.requireNonNull(userRepository, "userRepository must not be null");
        this.passwordEncoder = Objects.requireNonNull(passwordEncoder, "passwordEncoder must not be null");
        this.sessionManager = Objects.requireNonNull(sessionManager, "sessionManager must not be null");
    }

    @Override
    public User register(String rawUsername, String rawPassword) {
        String username = normalizeRequiredUsername(rawUsername);
        validatePassword(rawPassword);

        if (userRepository.existsByUsername(username)) {
            throw new BusinessRuleException("این نام کاربری قبلاً ثبت شده است.");
        }

        String passwordHash = passwordEncoder.encode(rawPassword);
        User toCreate = new User(null, username, passwordHash);
        return userRepository.save(toCreate);
    }

    @Override
    public User login(String rawUsername, String rawPassword) {
        String username = rawUsername == null ? "" : rawUsername.trim();
        if (username.isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            throw new ValidationException("نام کاربری و رمز عبور الزامی هستند.");
        }

        Optional<User> found = userRepository.findByUsername(username);
        if (found.isEmpty() || !passwordEncoder.matches(rawPassword, found.get().getPasswordHash())) {
            throw new BusinessRuleException("نام کاربری یا رمز عبور نادرست است.");
        }

        sessionManager.startSession(found.get());
        return found.get();
    }

    @Override
    public void logout() {
        sessionManager.clearSession();
    }

    @Override
    public Optional<User> getCurrentUser() {
        return sessionManager.getCurrentUser();
    }

    private String normalizeRequiredUsername(String rawUsername) {
        if (rawUsername == null || rawUsername.trim().isEmpty()) {
            throw new ValidationException("نام کاربری الزامی است.");
        }
        return rawUsername.trim();
    }

    private void validatePassword(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new ValidationException("رمز عبور الزامی است.");
        }
        if (rawPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("رمز عبور باید دست‌کم ۸ نویسه داشته باشد.");
        }
    }
}
