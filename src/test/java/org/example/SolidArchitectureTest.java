package org.example;

import org.example.cli.ConsoleApp;
import org.example.cli.ConsoleView;
import org.example.cli.MenuHandler;
import org.example.cli.SessionContext;
import org.example.model.entity.Task;
import org.example.model.entity.TodoList;
import org.example.model.entity.User;
import org.example.model.enums.Priority;
import org.example.model.enums.TaskStatus;
import org.example.model.value.OverdueTaskItem;
import org.example.repository.DataAccessException;
import org.example.repository.TaskRepository;
import org.example.repository.TodoListRepository;
import org.example.repository.inmemory.InMemoryTodoListRepository;
import org.example.repository.inmemory.InMemoryUserRepository;
import org.example.service.AuthService;
import org.example.service.TaskService;
import org.example.service.TodoListService;
import org.example.service.security.PasswordHasher;
import org.example.service.sorting.TaskSortStrategy;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies SOLID architectural guarantees: empty vs DataAccessException separation,
 * DIP constructor injection, OCP extensibility, and strict layer import boundaries.
 */
class SolidArchitectureTest {
    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2027-01-01T08:00:00Z"), ZoneOffset.UTC);

    @Test
    @DisplayName("DataAccessException is strictly distinguished from empty result («مورد یافت نشد»)")
    void distinguishesEmptyResultFromDataAccessFailure() {
        TaskRepository failingRepo = new TaskRepository() {
            @Override public long nextId() { throw new DataAccessException("storage offline"); }
            @Override public Optional<Task> findById(long id) { throw new DataAccessException("read timeout"); }
            @Override public List<Task> findByListIdAndOwnerId(long listId, long ownerId) { throw new DataAccessException("read timeout"); }
            @Override public List<Task> findAllByOwnerId(long ownerId) { throw new DataAccessException("read timeout"); }
            @Override public long countByListId(long listId) { throw new DataAccessException("read timeout"); }
            @Override public long countByListIdAndStatus(long listId, TaskStatus status) { throw new DataAccessException("read timeout"); }
            @Override public Task save(Task task) { throw new DataAccessException("disk full"); }
            @Override public boolean deleteById(long id) { throw new DataAccessException("disk full"); }
        };

        TodoListRepository listRepo = new InMemoryTodoListRepository();
        TodoList list = listRepo.save(new TodoList(listRepo.nextId(), 1L, "Work", LocalDateTime.now(FIXED_CLOCK)));
        TaskService taskService = new TaskService(failingRepo, listRepo, items -> items, FIXED_CLOCK);

        assertThrows(DataAccessException.class, () -> taskService.getTaskDetails(1L, 1L));
        assertThrows(DataAccessException.class, () -> taskService.getOverdueTasks(1L));
        assertThrows(DataAccessException.class, () -> taskService.getTasksInList(1L, list.getId()));

        // Verify CLI prints distinct data-access error instead of «مورد یافت نشد»
        MenuHandler failingHandler = new MenuHandler() {
            @Override public boolean supports(User currentUser) { return true; }
            @Override public boolean handle(SessionContext ctx) { throw new DataAccessException("اتصال مخزن قطع است"); }
        };
        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            // Wrap failing handler to stop on second call
            MenuHandler oneShot = new MenuHandler() {
                private int calls = 0;
                @Override public boolean supports(User currentUser) { return true; }
                @Override public boolean handle(SessionContext ctx) {
                    if (calls++ == 0) return failingHandler.handle(ctx);
                    return false;
                }
            };
            new ConsoleApp(List.of(oneShot), new SessionContext(), new ConsoleView()).run();
        } finally {
            System.setOut(originalOut);
        }
        String output = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("خطای دسترسی به داده‌ها"));
        assertFalse(output.contains("مورد یافت نشد"));
    }

    @Test
    @DisplayName("OCP & DIP: Services accept custom PasswordHasher and TaskSortStrategy without modification")
    void customAbstractionsPlugCleanly() {
        PasswordHasher fakeHasher = new PasswordHasher() {
            @Override public String hash(String rawPassword) { return "FAKE#" + rawPassword.length(); }
            @Override public boolean matches(String raw, String stored) { return stored.equals("FAKE#" + raw.length()); }
        };
        AuthService auth = new AuthService(new InMemoryUserRepository(), fakeHasher, FIXED_CLOCK);
        User user = auth.register("tester", "12345678");
        assertEquals("FAKE#8", user.getPasswordHash());
        assertEquals(user.getId(), auth.login("tester", "abcdefgh").getId());

        TaskSortStrategy byPriorityDesc = items -> items.stream()
                .sorted(Comparator.comparing(OverdueTaskItem::getPriority).reversed())
                .toList();
        TodoListRepository listRepo = new InMemoryTodoListRepository();
        TaskRepository taskRepo = new org.example.repository.inmemory.InMemoryTaskRepository();
        TodoList list = new TodoListService(listRepo, taskRepo, FIXED_CLOCK).createList(user.getId(), "فهرست");
        LocalDate today = LocalDate.now(FIXED_CLOCK);
        taskRepo.save(Task.restore(taskRepo.nextId(), list.getId(), user.getId(), "کم‌اولویت قدیمی",
                Priority.LOW, today.minusDays(5), TaskStatus.NOT_DONE, LocalDateTime.now(FIXED_CLOCK)));
        taskRepo.save(Task.restore(taskRepo.nextId(), list.getId(), user.getId(), "فوری جدیدتر",
                Priority.HIGH, today.minusDays(1), TaskStatus.NOT_DONE, LocalDateTime.now(FIXED_CLOCK)));

        TaskService taskService = new TaskService(taskRepo, listRepo, byPriorityDesc, FIXED_CLOCK);
        assertEquals(Priority.HIGH, taskService.getOverdueTasks(user.getId()).get(0).getPriority());
    }

    @Test
    @DisplayName("Layered Architecture: enforces strict import boundaries across model, service, repository, and cli")
    void layerImportBoundariesAreClean() throws IOException {
        Path srcMain = Path.of("src/main/java/org/example");
        assertNoForbiddenImport(srcMain.resolve("model"),
                List.of("org.example.cli", "org.example.service", "org.example.repository"));
        assertNoForbiddenImport(srcMain.resolve("service"),
                List.of("org.example.cli", "org.example.repository.inmemory"));
        assertNoForbiddenImport(srcMain.resolve("cli"),
                List.of("org.example.repository.inmemory", "org.example.repository.UserRepository",
                        "org.example.repository.TodoListRepository", "org.example.repository.TaskRepository"));
    }

    private void assertNoForbiddenImport(Path dir, List<String> forbiddenPrefixes) throws IOException {
        try (Stream<Path> files = Files.walk(dir)) {
            for (Path file : files.filter(p -> p.toString().endsWith(".java")).toList()) {
                String content = Files.readString(file, StandardCharsets.UTF_8);
                for (String prefix : forbiddenPrefixes) {
                    assertFalse(content.contains("import " + prefix),
                            "Layer violation in " + file + ": forbidden import " + prefix);
                }
            }
        }
    }
}
