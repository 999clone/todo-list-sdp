package org.example;

import org.example.model.entity.Task;
import org.example.model.entity.TodoList;
import org.example.model.entity.User;
import org.example.model.enums.Priority;
import org.example.model.enums.TaskStatus;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.ResourceNotFoundException;
import org.example.model.exception.ValidationException;
import org.example.model.value.TodoListSummary;
import org.example.repository.TaskRepository;
import org.example.repository.TodoListRepository;
import org.example.repository.inmemory.InMemoryTaskRepository;
import org.example.repository.inmemory.InMemoryTodoListRepository;
import org.example.repository.inmemory.InMemoryUserRepository;
import org.example.service.AuthService;
import org.example.service.TaskService;
import org.example.service.TodoListService;
import org.example.service.security.SaltedSha256PasswordHasher;
import org.example.service.sorting.OverdueDueDateThenIdSortStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TodoListServiceTest {
    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2027-01-01T08:00:00Z"), ZoneOffset.UTC);

    private TodoListService listService;
    private TaskService taskService;
    private User alice;
    private User bob;

    @BeforeEach
    void setUp() {
        TodoListRepository listRepo = new InMemoryTodoListRepository();
        TaskRepository taskRepo = new InMemoryTaskRepository();
        AuthService authService = new AuthService(new InMemoryUserRepository(), new SaltedSha256PasswordHasher(), FIXED_CLOCK);
        listService = new TodoListService(listRepo, taskRepo, FIXED_CLOCK);
        taskService = new TaskService(taskRepo, listRepo, new OverdueDueDateThenIdSortStrategy(), FIXED_CLOCK);

        alice = authService.register("alice", "password123");
        bob = authService.register("bob", "password123");
    }

    @Test
    @DisplayName("US 4: Trims name, enforces 1..40 char boundary, unique per user only")
    void createListRules() {
        TodoList oneChar = listService.createList(alice.getId(), " A ");
        assertEquals("A", oneChar.getName());
        TodoList fortyChars = listService.createList(alice.getId(), "x".repeat(40));
        assertEquals(40, fortyChars.getName().length());
        // Different user can reuse the exact same list name
        TodoList bobCopy = listService.createList(bob.getId(), "A");
        assertNotEquals(oneChar.getId(), bobCopy.getId());

        assertThrows(ValidationException.class, () -> listService.createList(alice.getId(), "   "));
        assertThrows(ValidationException.class, () -> listService.createList(alice.getId(), "x".repeat(41)));
        assertThrows(ValidationException.class, () -> listService.createList(alice.getId(), "😀".repeat(41)));
        TodoList emojiForty = listService.createList(alice.getId(), "😀".repeat(40));
        assertEquals(40, emojiForty.getName().codePointCount(0, emojiForty.getName().length()));
        assertThrows(BusinessRuleException.class, () -> listService.createList(alice.getId(), "  a  "));
    }

    @Test
    @DisplayName("US 5: Returns empty list when none exist; shows 0 for empty list and tracks only NOT_DONE tasks")
    void viewListsWithDynamicPendingCount() {
        assertTrue(listService.getUserLists(alice.getId()).isEmpty());

        TodoList work = listService.createList(alice.getId(), "کار");
        TodoList empty = listService.createList(alice.getId(), "شخصی");
        Task t1 = taskService.addTask(alice.getId(), work.getId(), "گزارش", Priority.HIGH, LocalDate.of(2027, 1, 5));
        taskService.addTask(alice.getId(), work.getId(), "مرور", Priority.LOW, null);

        List<TodoListSummary> before = listService.getUserLists(alice.getId());
        assertEquals(2, before.size());
        assertEquals(2, before.get(0).getPendingTaskCount());
        assertEquals(0, before.get(1).getPendingTaskCount());
        assertEquals(empty.getId(), before.get(1).getListId());

        taskService.changeTaskStatus(alice.getId(), t1.getId(), TaskStatus.DONE);
        assertEquals(1, listService.getUserLists(alice.getId()).get(0).getPendingTaskCount());
    }

    @Test
    @DisplayName("US 6: Deletes empty list only; DONE task blocks deletion; missing/other user returns «مورد یافت نشد»")
    void deleteListRules() {
        TodoList aliceList = listService.createList(alice.getId(), "پروژه");
        TodoList bobList = listService.createList(bob.getId(), "خصوصی");

        ResourceNotFoundException missing = assertThrows(ResourceNotFoundException.class,
                () -> listService.deleteList(alice.getId(), 999L));
        assertEquals("مورد یافت نشد", missing.getMessage());

        ResourceNotFoundException notOwner = assertThrows(ResourceNotFoundException.class,
                () -> listService.deleteList(alice.getId(), bobList.getId()));
        assertEquals("مورد یافت نشد", notOwner.getMessage());

        Task doneTask = taskService.addTask(alice.getId(), aliceList.getId(), "کار تمام‌شده", Priority.LOW, null);
        taskService.changeTaskStatus(alice.getId(), doneTask.getId(), TaskStatus.DONE);

        assertThrows(BusinessRuleException.class, () -> listService.deleteList(alice.getId(), aliceList.getId()));
        assertEquals(1, listService.getUserLists(alice.getId()).size(), "Rejected delete must leave data unchanged");

        taskService.deleteTask(alice.getId(), doneTask.getId(), true);
        listService.deleteList(alice.getId(), aliceList.getId());
        assertTrue(listService.getUserLists(alice.getId()).isEmpty());
    }
}
