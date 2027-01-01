package org.example.cli;

import org.example.model.enums.Priority;
import org.example.model.enums.TaskStatus;
import org.example.model.exception.ValidationException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.util.Scanner;

/**
 * Handles reading and syntactic parsing of terminal input (Presentation Layer helper, SRP).
 */
public class InputHelper {
    private static final DateTimeFormatter STRICT_ISO_DATE =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private final Scanner scanner;

    public InputHelper(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new IllegalStateException("ورودی ترمینال بسته شده است.");
        }
        return scanner.nextLine();
    }

    public long readLong(String prompt) {
        String raw = readLine(prompt).trim();
        try {
            return Long.parseLong(raw);
        } catch (NumberFormatException e) {
            throw new ValidationException("شناسه باید یک عدد صحیح معتبر باشد.");
        }
    }

    public Priority readPriority(String prompt) {
        return parsePriority(readLine(prompt));
    }

    public TaskStatus readStatus(String prompt) {
        return parseStatus(readLine(prompt));
    }

    public static Priority parsePriority(String raw) {
        if (raw == null) {
            throw new ValidationException("اولویت باید یکی از مقادیر کم (1)، متوسط (2) یا زیاد (3) باشد.");
        }
        return switch (raw.trim().toUpperCase(Locale.ROOT)) {
            case "1", "LOW", "کم" -> Priority.LOW;
            case "2", "MEDIUM", "متوسط" -> Priority.MEDIUM;
            case "3", "HIGH", "زیاد" -> Priority.HIGH;
            default -> throw new ValidationException("اولویت باید یکی از مقادیر کم (1)، متوسط (2) یا زیاد (3) باشد.");
        };
    }

    public static TaskStatus parseStatus(String raw) {
        if (raw == null) {
            throw new ValidationException("وضعیت باید یکی از مقادیر انجام‌نشده (1) یا انجام‌شده (2) باشد.");
        }
        return switch (raw.trim().toUpperCase(Locale.ROOT)) {
            case "1", "NOT_DONE", "انجام‌نشده", "انجام نشده" -> TaskStatus.NOT_DONE;
            case "2", "DONE", "انجام‌شده", "انجام شده" -> TaskStatus.DONE;
            default -> throw new ValidationException("وضعیت باید یکی از مقادیر انجام‌نشده (1) یا انجام‌شده (2) باشد.");
        };
    }

    public static LocalDate parseStrictDate(String raw) {
        if (raw == null) {
            throw new ValidationException("تاریخ مهلت باید یک تاریخ معتبر میلادی با قالب YYYY-MM-DD باشد.");
        }
        try {
            return LocalDate.parse(raw.trim(), STRICT_ISO_DATE);
        } catch (DateTimeParseException e) {
            throw new ValidationException("تاریخ مهلت باید یک تاریخ معتبر میلادی با قالب YYYY-MM-DD باشد.");
        }
    }

    public boolean readConfirmation(String prompt) {
        String ans = readLine(prompt).trim().toLowerCase(Locale.ROOT);
        return ans.equals("y") || ans.equals("yes") || ans.equals("بله");
    }
}
