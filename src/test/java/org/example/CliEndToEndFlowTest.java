package org.example;

import org.example.cli.AuthenticatedMenuHandler;
import org.example.cli.ConsoleApp;
import org.example.cli.ConsoleView;
import org.example.cli.GuestMenuHandler;
import org.example.cli.InputHelper;
import org.example.cli.ListMenuHandler;
import org.example.cli.SessionContext;
import org.example.cli.TaskMenuHandler;
import org.example.repository.TaskRepository;
import org.example.repository.TodoListRepository;
import org.example.repository.UserRepository;
import org.example.repository.inmemory.InMemoryTaskRepository;
import org.example.repository.inmemory.InMemoryTodoListRepository;
import org.example.repository.inmemory.InMemoryUserRepository;
import org.example.service.AuthService;
import org.example.service.TaskService;
import org.example.service.TodoListService;
import org.example.service.security.SaltedSha256PasswordHasher;
import org.example.service.sorting.OverdueDueDateThenIdSortStrategy;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * End-to-end scripted CLI test exercising the refactored application through {@link ConsoleApp}.
 */
class CliEndToEndFlowTest {

    @Test
    @DisplayName("Full interactive CLI flow covers US 1-11 including «بدون مهلت», «مورد یافت نشد», cancel delete, and logout")
    void fullCliScenario() {
        Clock clock = Clock.fixed(Instant.parse("2027-01-01T08:00:00Z"), ZoneOffset.UTC);
        UserRepository userRepo = new InMemoryUserRepository();
        TodoListRepository listRepo = new InMemoryTodoListRepository();
        TaskRepository taskRepo = new InMemoryTaskRepository();

        AuthService auth = new AuthService(userRepo, new SaltedSha256PasswordHasher(), clock);
        TodoListService lists = new TodoListService(listRepo, taskRepo, clock);
        TaskService tasks = new TaskService(taskRepo, listRepo, new OverdueDueDateThenIdSortStrategy(), clock);

        String script = String.join("\n",
                "1", "alice", "password123",          // US 1: Register
                "2", "alice", "wrongpass",            // US 2: Failed login -> stays guest
                "2", "alice", "password123",          // US 2: Successful login
                "2",                                  // US 5: No lists yet
                "1", "دانشگاه",                       // US 4: Create list 1
                "1", "خالی",                          // US 4: Create list 2
                "4", "1", "پروژه جاوا", "3", "",      // US 7: Add task without due date
                "5", "1",                             // US 8: View list 1 -> shows بدون مهلت
                "6", "1", "", "", "",                 // US 9: No-op edit (all Enter) -> no change message
                "6", "1", "پروژه معماری", "2", "2027-01-10", // US 9: Edit task
                "7", "999",                           // US 10: Non-existent id checked before status input
                "7", "1", "2",                        // US 10: Mark DONE
                "2",                                  // US 5: Count updated to 0
                "3", "1",                             // US 6: Reject delete non-empty (DONE task blocks)
                "8", "1", "n",                        // US 11: Cancel delete
                "8", "1", "y",                        // US 11: Confirm delete
                "3", "1",                             // US 6: Now delete empty list 1
                "3", "999",                           // Shared rule: مورد یافت نشد
                "9",                                  // US 12: No overdue tasks
                "10",                                 // US 3: Logout
                "0"                                   // Exit
        ) + "\n";

        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            InputHelper input = new InputHelper(new Scanner(
                    new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8));
            ConsoleView view = new ConsoleView();
            SessionContext session = new SessionContext();
            GuestMenuHandler guest = new GuestMenuHandler(auth, input, view);
            AuthenticatedMenuHandler user = new AuthenticatedMenuHandler(
                    new ListMenuHandler(lists, input, view),
                    new TaskMenuHandler(tasks, input, view),
                    input, view);
            new ConsoleApp(List.of(guest, user), session, view).run();
        } finally {
            System.setOut(originalOut);
        }

        String out = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(out.contains("نام کاربری یا رمز عبور نادرست است"));
        assertTrue(out.contains("شما هنوز هیچ فهرستی ایجاد نکرده‌اید"));
        assertTrue(out.contains("بدون مهلت"));
        assertTrue(out.contains("هیچ تغییری اعمال نشد"));
        assertTrue(out.contains("کار با شناسه 1 ویرایش شد"));
        assertTrue(out.contains("کارهای انجام‌نشده: 0"));
        assertTrue(out.contains("فقط فهرست خالی قابل حذف است"));
        assertTrue(out.contains("حذف کار لغو شد"));
        assertTrue(out.contains("کار با موفقیت حذف شد"));
        assertTrue(out.contains("مورد یافت نشد"));
        assertTrue(out.contains("هیچ کار عقب‌افتاده‌ای وجود ندارد"));
        assertTrue(out.contains("با موفقیت از حساب کاربری خارج شدید"));
    }
}
