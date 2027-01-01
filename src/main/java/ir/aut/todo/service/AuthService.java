package ir.aut.todo.service;

import ir.aut.todo.exception.BusinessRuleException;
import ir.aut.todo.exception.UnauthorizedException;
import ir.aut.todo.exception.ValidationException;
import ir.aut.todo.model.User;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Initial in-memory authentication service (Stage 2).
 * Directly owns storage and password hashing before Stage 3 refactoring.
 */
public class AuthService {
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int PBKDF2_ITERATIONS = 65_536;
    private static final int SALT_BYTES = 16;
    private static final int HASH_BITS = 256;
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";

    private final Map<Long, User> users = new LinkedHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);
    private final SecureRandom secureRandom = new SecureRandom();
    private User currentUser;

    public User register(String rawUsername, String rawPassword) {
        String username = normalizeRequiredUsername(rawUsername);
        validatePassword(rawPassword);

        boolean duplicate = users.values().stream().anyMatch(u -> u.hasUsername(username));
        if (duplicate) {
            throw new BusinessRuleException("این نام کاربری قبلاً ثبت شده است.");
        }

        long id = idSequence.getAndIncrement();
        String hash = hashPassword(rawPassword);
        User user = new User(id, username, hash);
        users.put(id, user);
        return user;
    }

    public User login(String rawUsername, String rawPassword) {
        String username = rawUsername == null ? "" : rawUsername.trim();
        if (username.isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            throw new ValidationException("نام کاربری و رمز عبور الزامی هستند.");
        }

        User found = users.values().stream()
                .filter(u -> u.hasUsername(username))
                .findFirst()
                .orElse(null);

        if (found == null || !verifyPassword(rawPassword, found.getPasswordHash())) {
            throw new BusinessRuleException("نام کاربری یا رمز عبور نادرست است.");
        }

        currentUser = found;
        return found;
    }

    public void logout() {
        currentUser = null;
    }

    public Optional<User> getCurrentUser() {
        return Optional.ofNullable(currentUser);
    }

    public User requireCurrentUser() {
        if (currentUser == null) {
            throw new UnauthorizedException();
        }
        return currentUser;
    }

    public Optional<User> findByUsername(String rawUsername) {
        if (rawUsername == null) {
            return Optional.empty();
        }
        String trimmed = rawUsername.trim();
        return users.values().stream()
                .filter(u -> u.hasUsername(trimmed))
                .findFirst();
    }

    private String normalizeRequiredUsername(String rawUsername) {
        if (rawUsername == null || rawUsername.trim().isEmpty()) {
            throw new ValidationException("نام کاربری الزامی است.");
        }
        return rawUsername.trim();
    }

    private void validatePassword(String rawPassword) {
        if (rawPassword == null || rawPassword.isEmpty()) {
            throw new ValidationException("رمز عبور الزامی است.");
        }
        if (rawPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("رمز عبور باید دست‌کم ۸ نویسه داشته باشد.");
        }
    }

    private String hashPassword(String rawPassword) {
        byte[] salt = new byte[SALT_BYTES];
        secureRandom.nextBytes(salt);
        byte[] derived = pbkdf2(rawPassword, salt, PBKDF2_ITERATIONS, HASH_BITS);
        return PBKDF2_ITERATIONS + ":"
                + Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(derived);
    }

    private boolean verifyPassword(String rawPassword, String encoded) {
        String[] parts = encoded.split(":");
        if (parts.length != 3) {
            return false;
        }
        int iterations = Integer.parseInt(parts[0]);
        byte[] salt = Base64.getDecoder().decode(parts[1]);
        byte[] expected = Base64.getDecoder().decode(parts[2]);
        byte[] actual = pbkdf2(rawPassword, salt, iterations, expected.length * 8);
        return MessageDigest.isEqual(expected, actual);
    }

    private byte[] pbkdf2(String password, byte[] salt, int iterations, int keyBits) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, keyBits);
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            return factory.generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("خطا در هش کردن رمز عبور", e);
        }
    }
}
