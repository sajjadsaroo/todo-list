package ir.aut.todo.cli;

import ir.aut.todo.domain.model.User;
import ir.aut.todo.service.AuthService;

import java.util.Objects;

/**
 * CLI handler for account operations (US1-US3).
 */
public class AuthCliHandler {
    private final AuthService authService;
    private final ConsoleIo io;

    public AuthCliHandler(AuthService authService, ConsoleIo io) {
        this.authService = Objects.requireNonNull(authService, "authService must not be null");
        this.io = Objects.requireNonNull(io, "io must not be null");
    }

    public void handleRegister() {
        String username = io.requireInput("نام کاربری: ");
        String password = io.requireInput("رمز عبور (حداقل ۸ نویسه): ");
        User user = authService.register(username, password);
        io.println("ثبت‌نام با موفقیت انجام شد. شناسه کاربر: " + user.getId());
    }

    public void handleLogin() {
        String username = io.requireInput("نام کاربری: ");
        String password = io.requireInput("رمز عبور: ");
        User user = authService.login(username, password);
        io.println("ورود موفق. خوش آمدید " + user.getUsername() + "!");
    }

    public void handleLogout() {
        authService.logout();
        io.println("با موفقیت از حساب کاربری خارج شدید.");
    }
}
