package ir.aut.todo.security;

/**
 * Abstraction for one-way password hashing and verification (DIP / OCP).
 */
public interface PasswordEncoder {
    /**
     * Produces a salted one-way hash for the given non-empty raw password.
     *
     * @param rawPassword plaintext password to encode
     * @return encoded password representation suitable for persistence
     */
    String encode(String rawPassword);

    /**
     * Verifies whether a raw password matches a previously encoded hash.
     *
     * @param rawPassword     plaintext candidate password
     * @param encodedPassword stored encoded password hash
     * @return {@code true} if the password matches; {@code false} otherwise
     */
    boolean matches(String rawPassword, String encodedPassword);
}
