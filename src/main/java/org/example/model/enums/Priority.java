package org.example.model.enums;

/**
 * Priority levels allowed for a task (US 7 & US 9).
 */
public enum Priority {
    LOW("کم"),
    MEDIUM("متوسط"),
    HIGH("زیاد");

    private final String persianLabel;

    Priority(String persianLabel) {
        this.persianLabel = persianLabel;
    }

    public String getPersianLabel() {
        return persianLabel;
    }
}
