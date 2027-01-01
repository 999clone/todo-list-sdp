package org.example.cli;

import org.example.model.entity.Task;
import org.example.model.enums.Priority;
import org.example.model.enums.TaskStatus;
import org.example.model.value.DueDateUpdate;
import org.example.service.TaskService;

import java.time.LocalDate;
import java.util.Objects;

/**
 * CLI action handler for task management use cases (US 7 to US 12) (SRP).
 */
public class TaskMenuHandler {
    private final TaskService taskService;
    private final InputHelper input;
    private final ConsoleView view;

    public TaskMenuHandler(TaskService taskService, InputHelper input, ConsoleView view) {
        this.taskService = Objects.requireNonNull(taskService, "taskService must not be null");
        this.input = Objects.requireNonNull(input, "input must not be null");
        this.view = Objects.requireNonNull(view, "view must not be null");
    }

    public void addTask(long userId) {
        long listId = input.readLong("شناسه فهرست مقصد: ");
        taskService.ensureListAccessible(userId, listId);
        String title = input.readLine("عنوان کار (۱ تا ۸۰ نویسه): ");
        Priority priority = input.readPriority("اولویت (1: کم، 2: متوسط، 3: زیاد): ");
        String dueRaw = input.readLine("مهلت میلادی (YYYY-MM-DD، خالی برای بدون مهلت): ").trim();
        LocalDate dueDate = dueRaw.isEmpty() ? null : InputHelper.parseStrictDate(dueRaw);
        Task created = taskService.addTask(userId, listId, title, priority, dueDate);
        view.showMessage("کار با شناسه " + created.getId() + " اضافه شد.");
    }

    public void viewTasksInList(long userId) {
        long listId = input.readLong("شناسه فهرست: ");
        view.showTasks(taskService.getTasksInList(userId, listId));
    }

    public void editTask(long userId) {
        long taskId = input.readLong("شناسه کار برای ویرایش: ");
        Task current = taskService.getTaskDetails(userId, taskId);
        String currentDue = current.getDueDate() != null ? current.getDueDate().toString() : ConsoleView.NO_DUE_DATE_LABEL;
        view.showMessage("وضعیت فعلی -> عنوان: " + current.getTitle()
                + " | اولویت: " + current.getPriority().getPersianLabel()
                + " | مهلت: " + currentDue);
        String titleRaw = input.readLine("عنوان جدید (Enter برای بدون تغییر): ");
        String newTitle = titleRaw.isEmpty() ? null : titleRaw;
        String prioRaw = input.readLine("اولویت جدید (1: کم، 2: متوسط، 3: زیاد، Enter برای بدون تغییر): ").trim();
        Priority newPriority = prioRaw.isEmpty() ? null : InputHelper.parsePriority(prioRaw);
        String dueRaw = input.readLine("مهلت جدید YYYY-MM-DD (خط تیره - برای حذف مهلت، Enter برای بدون تغییر): ").trim();
        DueDateUpdate dueUpdate;
        if (dueRaw.isEmpty()) {
            dueUpdate = DueDateUpdate.keep();
        } else if (dueRaw.equals("-")) {
            dueUpdate = DueDateUpdate.clear();
        } else {
            dueUpdate = DueDateUpdate.set(InputHelper.parseStrictDate(dueRaw));
        }
        Task updated = taskService.editTask(userId, taskId, newTitle, newPriority, dueUpdate);
        boolean unchanged = Objects.equals(current.getTitle(), updated.getTitle())
                && current.getPriority() == updated.getPriority()
                && Objects.equals(current.getDueDate(), updated.getDueDate());
        if (unchanged) {
            view.showMessage("هیچ تغییری اعمال نشد.");
        } else {
            view.showMessage("کار با شناسه " + updated.getId() + " ویرایش شد.");
        }
    }

    public void changeStatus(long userId) {
        long taskId = input.readLong("شناسه کار: ");
        taskService.getTaskDetails(userId, taskId);
        TaskStatus targetStatus = input.readStatus("وضعیت جدید (1: انجام‌نشده، 2: انجام‌شده): ");
        taskService.changeTaskStatus(userId, taskId, targetStatus);
        view.showMessage("وضعیت کار با موفقیت به‌روزرسانی شد.");
    }

    public void deleteTask(long userId) {
        long taskId = input.readLong("شناسه کار برای حذف: ");
        Task task = taskService.getTaskDetails(userId, taskId);
        boolean confirmed = input.readConfirmation(
                "آیا از حذف کار «" + task.getTitle() + "» مطمئن هستید؟ (بله/خیر): "
        );
        boolean deleted = taskService.deleteTask(userId, taskId, confirmed);
        view.showMessage(deleted ? "کار با موفقیت حذف شد." : "حذف کار لغو شد؛ کار در فهرست باقی ماند.");
    }

    public void viewOverdueTasks(long userId) {
        view.showOverdueTasks(taskService.getOverdueTasks(userId));
    }
}
