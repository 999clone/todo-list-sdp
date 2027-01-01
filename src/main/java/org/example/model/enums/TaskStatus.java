package org.example.model.enums;

/**
 * Lifecycle status of a task (US 7, US 8, US 9, US 10, US 12).
 */
public enum TaskStatus {
    NOT_DONE("انجام‌نشده"),
    DONE("انجام‌شده");

    private final String persianLabel;

    TaskStatus(String persianLabel) {
        this.persianLabel = persianLabel;
    }

    public String getPersianLabel() {
        return persianLabel;
    }
}
