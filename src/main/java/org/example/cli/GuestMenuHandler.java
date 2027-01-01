package org.example.cli;

import org.example.model.entity.User;
import org.example.service.AuthService;

import java.util.Objects;

/**
 * Handles the guest menu covering registration (US 1) and login (US 2) (SRP &amp; OCP).
 */
public class GuestMenuHandler implements MenuHandler {
    private final AuthService authService;
    private final InputHelper input;
    private final ConsoleView view;

    public GuestMenuHandler(AuthService authService, InputHelper input, ConsoleView view) {
        this.authService = Objects.requireNonNull(authService, "authService must not be null");
        this.input = Objects.requireNonNull(input, "input must not be null");
        this.view = Objects.requireNonNull(view, "view must not be null");
    }

    @Override
    public boolean supports(User currentUser) {
        return currentUser == null;
    }

    @Override
    public boolean handle(SessionContext sessionContext) {
        view.showMessage("\n--- منوی مهمان ---");
        view.showMessage("1. ثبت‌نام");
        view.showMessage("2. ورود");
        view.showMessage("0. خروج از برنامه");
        String choice = input.readLine("انتخاب شما: ").trim();

        switch (choice) {
            case "1" -> {
                String username = input.readLine("نام کاربری: ");
                String password = input.readLine("رمز عبور (دست‌کم ۸ نویسه): ");
                User user = authService.register(username, password);
                view.showMessage("ثبت‌نام با موفقیت انجام شد. شناسه کاربر: " + user.getId());
            }
            case "2" -> {
                String username = input.readLine("نام کاربری: ");
                String password = input.readLine("رمز عبور: ");
                User authenticated = authService.login(username, password);
                sessionContext.login(authenticated);
                view.showMessage("خوش آمدید، " + authenticated.getUsername() + "!");
            }
            case "0" -> {
                return false;
            }
            default -> view.showMessage("گزینه نامعتبر است.");
        }
        return true;
    }
}
