package org.example.cli;

import org.example.model.entity.Task;
import org.example.model.value.OverdueTaskItem;
import org.example.model.value.TodoListSummary;

import java.util.List;

/**
 * Formats Persian console output for lists, tasks, and overdue tasks (SRP).
 * Presentation labels such as «بدون مهلت» live here rather than inside the pure Domain Model.
 */
public class ConsoleView {
    public static final String NO_DUE_DATE_LABEL = "بدون مهلت";

    public void showBanner() {
        System.out.println("===================================================");
        System.out.println("     سامانه مدیریت کارهای روزانه (To Do List)     ");
        System.out.println("===================================================");
    }

    public void showListSummaries(List<TodoListSummary> summaries) {
        if (summaries.isEmpty()) {
            System.out.println("شما هنوز هیچ فهرستی ایجاد نکرده‌اید.");
            return;
        }
        System.out.println("\n--- فهرست‌های شما ---");
        for (TodoListSummary s : summaries) {
            System.out.printf("شناسه: %d | نام: %s | کارهای انجام‌نشده: %d%n",
                    s.getListId(), s.getName(), s.getPendingTaskCount());
        }
    }

    public void showTasks(List<Task> tasks) {
        if (tasks.isEmpty()) {
            System.out.println("این فهرست هیچ کاری ندارد.");
            return;
        }
        System.out.println("\n--- کارهای فهرست ---");
        for (Task t : tasks) {
            String due = t.getDueDate() != null ? t.getDueDate().toString() : NO_DUE_DATE_LABEL;
            System.out.printf("شناسه: %d | عنوان: %s | اولویت: %s | مهلت: %s | وضعیت: %s%n",
                    t.getId(),
                    t.getTitle(),
                    t.getPriority().getPersianLabel(),
                    due,
                    t.getStatus().getPersianLabel());
        }
    }

    public void showOverdueTasks(List<OverdueTaskItem> items) {
        if (items.isEmpty()) {
            System.out.println("هیچ کار عقب‌افتاده‌ای وجود ندارد.");
            return;
        }
        System.out.println("\n--- کارهای عقب‌افتاده ---");
        for (OverdueTaskItem item : items) {
            System.out.printf("فهرست: %s | شناسه: %d | عنوان: %s | اولویت: %s | مهلت: %s | وضعیت: %s%n",
                    item.getListName(),
                    item.getTaskId(),
                    item.getTitle(),
                    item.getPriority().getPersianLabel(),
                    item.getDueDate(),
                    item.getStatus().getPersianLabel());
        }
    }

    public void showMessage(String message) {
        System.out.println(message);
    }

    public void showDomainError(String message) {
        System.out.println("\n⚠ " + message + "\n");
    }

    public void showDataAccessError(String message) {
        System.out.println("\n❌ خطای دسترسی به داده‌ها: " + message + "\n");
    }
}
