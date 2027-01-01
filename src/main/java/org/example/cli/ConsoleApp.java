package org.example.cli;

import org.example.model.entity.Task;
import org.example.model.entity.TodoList;
import org.example.model.entity.User;
import org.example.model.enums.Priority;
import org.example.model.enums.TaskStatus;
import org.example.model.exception.DomainException;
import org.example.model.value.DueDateUpdate;
import org.example.model.value.OverdueTaskItem;
import org.example.model.value.TodoListSummary;
import org.example.service.AuthService;
import org.example.service.TaskService;
import org.example.service.TodoListService;

import java.time.LocalDate;
import java.util.List;

/**
 * Initial (v1) monolithic CLI handling session, guest menu, list menu, task menu, and formatting.
 * Refactored in Stage 3 into cohesive MenuHandler classes, SessionContext, and ConsoleView (SRP & OCP).
 */
public class ConsoleApp {
    private static final String NO_DUE_DATE_LABEL = "بدون مهلت";

    private final AuthService authService;
    private final TodoListService listService;
    private final TaskService taskService;
    private final InputHelper input;
    private User currentUser;

    public ConsoleApp(AuthService authService,
                      TodoListService listService,
                      TaskService taskService,
                      InputHelper input) {
        this.authService = authService;
        this.listService = listService;
        this.taskService = taskService;
        this.input = input;
    }

    public void run() {
        System.out.println("===================================================");
        System.out.println("     سامانه مدیریت کارهای روزانه (To Do List)     ");
        System.out.println("===================================================");

        boolean running = true;
        while (running) {
            try {
                if (currentUser == null) {
                    running = handleGuestMenu();
                } else {
                    running = handleUserMenu();
                }
            } catch (DomainException e) {
                System.out.println("\n⚠ " + e.getMessage() + "\n");
            } catch (IllegalStateException e) {
                running = false;
            }
        }
        System.out.println("خدانگهدار!");
    }

    private boolean handleGuestMenu() {
        System.out.println("\n--- منوی مهمان ---");
        System.out.println("1. ثبت‌نام");
        System.out.println("2. ورود");
        System.out.println("0. خروج از برنامه");
        String choice = input.readLine("انتخاب شما: ").trim();
        switch (choice) {
            case "1" -> {
                String username = input.readLine("نام کاربری: ");
                String password = input.readLine("رمز عبور (دست‌کم ۸ نویسه): ");
                User user = authService.register(username, password);
                System.out.println("ثبت‌نام با موفقیت انجام شد. شناسه کاربر: " + user.getId());
            }
            case "2" -> {
                String username = input.readLine("نام کاربری: ");
                String password = input.readLine("رمز عبور: ");
                currentUser = authService.login(username, password);
                System.out.println("خوش آمدید، " + currentUser.getUsername() + "!");
            }
            case "0" -> {
                return false;
            }
            default -> System.out.println("گزینه نامعتبر است.");
        }
        return true;
    }

    private boolean handleUserMenu() {
        System.out.println("\n--- منوی کاربری (" + currentUser.getUsername() + ") ---");
        System.out.println("1. ایجاد فهرست جدید");
        System.out.println("2. مشاهده فهرست‌ها");
        System.out.println("3. حذف فهرست خالی");
        System.out.println("4. افزودن کار به فهرست");
        System.out.println("5. مشاهده کارهای یک فهرست");
        System.out.println("6. ویرایش کار");
        System.out.println("7. تغییر وضعیت کار");
        System.out.println("8. حذف کار");
        System.out.println("9. مشاهده کارهای عقب‌افتاده");
        System.out.println("10. خروج از حساب کاربری");
        System.out.println("0. خروج از برنامه");
        String choice = input.readLine("انتخاب شما: ").trim();
        long userId = currentUser.getId();

        switch (choice) {
            case "1" -> {
                String name = input.readLine("نام فهرست (۱ تا ۴۰ نویسه): ");
                TodoList created = listService.createList(userId, name);
                System.out.println("فهرست با شناسه " + created.getId() + " ایجاد شد.");
            }
            case "2" -> {
                List<TodoListSummary> summaries = listService.getUserLists(userId);
                if (summaries.isEmpty()) {
                    System.out.println("شما هنوز هیچ فهرستی ایجاد نکرده‌اید.");
                } else {
                    for (TodoListSummary s : summaries) {
                        System.out.printf("شناسه: %d | نام: %s | کارهای انجام‌نشده: %d%n",
                                s.getListId(), s.getName(), s.getPendingTaskCount());
                    }
                }
            }
            case "3" -> {
                long listId = input.readLong("شناسه فهرست برای حذف: ");
                listService.deleteList(userId, listId);
                System.out.println("فهرست با موفقیت حذف شد.");
            }
            case "4" -> {
                long listId = input.readLong("شناسه فهرست مقصد: ");
                taskService.ensureListAccessible(userId, listId);
                String title = input.readLine("عنوان کار (۱ تا ۸۰ نویسه): ");
                Priority priority = input.readPriority("اولویت (1: کم، 2: متوسط، 3: زیاد): ");
                String dueRaw = input.readLine("مهلت میلادی (YYYY-MM-DD، خالی برای بدون مهلت): ").trim();
                LocalDate dueDate = dueRaw.isEmpty() ? null : InputHelper.parseStrictDate(dueRaw);
                Task task = taskService.addTask(userId, listId, title, priority, dueDate);
                System.out.println("کار با شناسه " + task.getId() + " اضافه شد.");
            }
            case "5" -> {
                long listId = input.readLong("شناسه فهرست: ");
                List<Task> tasks = taskService.getTasksInList(userId, listId);
                if (tasks.isEmpty()) {
                    System.out.println("این فهرست هیچ کاری ندارد.");
                } else {
                    for (Task t : tasks) {
                        String due = t.getDueDate() != null ? t.getDueDate().toString() : NO_DUE_DATE_LABEL;
                        System.out.printf("شناسه: %d | عنوان: %s | اولویت: %s | مهلت: %s | وضعیت: %s%n",
                                t.getId(), t.getTitle(), t.getPriority().getPersianLabel(), due, t.getStatus().getPersianLabel());
                    }
                }
            }
            case "6" -> {
                long taskId = input.readLong("شناسه کار برای ویرایش: ");
                Task current = taskService.getTaskDetails(userId, taskId);
                String titleRaw = input.readLine("عنوان جدید (Enter برای بدون تغییر): ");
                String newTitle = titleRaw.isEmpty() ? null : titleRaw;
                String prioRaw = input.readLine("اولویت جدید (1: کم، 2: متوسط، 3: زیاد، Enter برای بدون تغییر): ").trim();
                Priority newPrio = prioRaw.isEmpty() ? null : InputHelper.parsePriority(prioRaw);
                String dueRaw = input.readLine("مهلت جدید YYYY-MM-DD (خط تیره - برای حذف مهلت، Enter برای بدون تغییر): ").trim();
                DueDateUpdate dueUpdate;
                if (dueRaw.isEmpty()) {
                    dueUpdate = DueDateUpdate.keep();
                } else if (dueRaw.equals("-")) {
                    dueUpdate = DueDateUpdate.clear();
                } else {
                    dueUpdate = DueDateUpdate.set(InputHelper.parseStrictDate(dueRaw));
                }
                Task updated = taskService.editTask(userId, taskId, newTitle, newPrio, dueUpdate);
                boolean unchanged = java.util.Objects.equals(current.getTitle(), updated.getTitle())
                        && current.getPriority() == updated.getPriority()
                        && java.util.Objects.equals(current.getDueDate(), updated.getDueDate());
                System.out.println(unchanged ? "هیچ تغییری اعمال نشد." : "کار با شناسه " + updated.getId() + " ویرایش شد.");
            }
            case "7" -> {
                long taskId = input.readLong("شناسه کار: ");
                taskService.getTaskDetails(userId, taskId);
                TaskStatus status = InputHelper.parseStatus(
                        input.readLine("وضعیت جدید (1: انجام‌نشده، 2: انجام‌شده): ")
                );
                taskService.changeTaskStatus(userId, taskId, status);
                System.out.println("وضعیت کار با موفقیت به‌روزرسانی شد.");
            }
            case "8" -> {
                long taskId = input.readLong("شناسه کار برای حذف: ");
                Task task = taskService.getTaskDetails(userId, taskId);
                boolean confirmed = input.readConfirmation(
                        "آیا از حذف کار «" + task.getTitle() + "» مطمئن هستید؟ (بله/خیر): "
                );
                boolean deleted = taskService.deleteTask(userId, taskId, confirmed);
                System.out.println(deleted ? "کار با موفقیت حذف شد." : "حذف کار لغو شد؛ کار در فهرست باقی ماند.");
            }
            case "9" -> {
                List<OverdueTaskItem> overdue = taskService.getOverdueTasks(userId);
                if (overdue.isEmpty()) {
                    System.out.println("هیچ کار عقب‌افتاده‌ای وجود ندارد.");
                } else {
                    for (OverdueTaskItem item : overdue) {
                        System.out.printf("فهرست: %s | شناسه: %d | عنوان: %s | اولویت: %s | مهلت: %s | وضعیت: %s%n",
                                item.getListName(), item.getTaskId(), item.getTitle(),
                                item.getPriority().getPersianLabel(), item.getDueDate(), item.getStatus().getPersianLabel());
                    }
                }
            }
            case "10" -> {
                currentUser = null;
                System.out.println("با موفقیت از حساب کاربری خارج شدید.");
            }
            case "0" -> {
                return false;
            }
            default -> System.out.println("گزینه نامعتبر است.");
        }
        return true;
    }
}
