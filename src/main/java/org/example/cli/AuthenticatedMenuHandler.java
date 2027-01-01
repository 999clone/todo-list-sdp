package org.example.cli;

import org.example.model.entity.User;

import java.util.Objects;

/**
 * Menu handler for authenticated users, delegating list actions (US 4-6),
 * task actions (US 7-12), and session logout (US 3) (SRP &amp; OCP).
 */
public class AuthenticatedMenuHandler implements MenuHandler {
    private final ListMenuHandler listMenuHandler;
    private final TaskMenuHandler taskMenuHandler;
    private final InputHelper input;
    private final ConsoleView view;

    public AuthenticatedMenuHandler(ListMenuHandler listMenuHandler,
                                    TaskMenuHandler taskMenuHandler,
                                    InputHelper input,
                                    ConsoleView view) {
        this.listMenuHandler = Objects.requireNonNull(listMenuHandler, "listMenuHandler must not be null");
        this.taskMenuHandler = Objects.requireNonNull(taskMenuHandler, "taskMenuHandler must not be null");
        this.input = Objects.requireNonNull(input, "input must not be null");
        this.view = Objects.requireNonNull(view, "view must not be null");
    }

    @Override
    public boolean supports(User currentUser) {
        return currentUser != null;
    }

    @Override
    public boolean handle(SessionContext sessionContext) {
        long userId = sessionContext.requireAuthenticatedUserId();
        view.showMessage("\n--- منوی کاربری (" + sessionContext.getCurrentUser().getUsername() + ") ---");
        view.showMessage("1. ایجاد فهرست جدید");
        view.showMessage("2. مشاهده فهرست‌ها");
        view.showMessage("3. حذف فهرست خالی");
        view.showMessage("4. افزودن کار به فهرست");
        view.showMessage("5. مشاهده کارهای یک فهرست");
        view.showMessage("6. ویرایش کار");
        view.showMessage("7. تغییر وضعیت کار");
        view.showMessage("8. حذف کار");
        view.showMessage("9. مشاهده کارهای عقب‌افتاده");
        view.showMessage("10. خروج از حساب کاربری");
        view.showMessage("0. خروج از برنامه");
        String choice = input.readLine("انتخاب شما: ").trim();

        switch (choice) {
            case "1" -> listMenuHandler.createList(userId);
            case "2" -> listMenuHandler.viewLists(userId);
            case "3" -> listMenuHandler.deleteList(userId);
            case "4" -> taskMenuHandler.addTask(userId);
            case "5" -> taskMenuHandler.viewTasksInList(userId);
            case "6" -> taskMenuHandler.editTask(userId);
            case "7" -> taskMenuHandler.changeStatus(userId);
            case "8" -> taskMenuHandler.deleteTask(userId);
            case "9" -> taskMenuHandler.viewOverdueTasks(userId);
            case "10" -> {
                sessionContext.logout();
                view.showMessage("با موفقیت از حساب کاربری خارج شدید.");
            }
            case "0" -> {
                return false;
            }
            default -> view.showMessage("گزینه نامعتبر است.");
        }
        return true;
    }
}
