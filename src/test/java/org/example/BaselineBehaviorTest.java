package org.example;

import org.example.model.entity.Task;
import org.example.model.entity.TodoList;
import org.example.model.entity.User;
import org.example.model.enums.Priority;
import org.example.model.enums.TaskStatus;
import org.example.model.exception.AuthenticationException;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.ResourceNotFoundException;
import org.example.model.exception.ValidationException;
import org.example.model.value.DueDateUpdate;
import org.example.model.value.OverdueTaskItem;
import org.example.model.value.TodoListSummary;
import org.example.service.AuthService;
import org.example.service.InMemoryDataStore;
import org.example.service.TaskService;
import org.example.service.TodoListService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Baseline (v1) unit tests covering all 12 user stories and key rejection rules.
 */
class BaselineBehaviorTest {
    private InMemoryDataStore store;
    private AuthService authService;
    private TodoListService listService;
    private TaskService taskService;

    @BeforeEach
    void setUp() {
        store = new InMemoryDataStore();
        authService = new AuthService(store);
        listService = new TodoListService(store);
        taskService = new TaskService(store);
    }

    @Test
    @DisplayName("US 1 & US 2: Register trims username, hashes password, enforces uniqueness & length; login works")
    void authStories() {
        User u1 = authService.register("  shervin  ", "password123");
        assertEquals("shervin", u1.getUsername().getValue());
        assertNotEquals("password123", u1.getPasswordHash());
        assertTrue(u1.getPasswordHash().contains(":"));

        assertThrows(BusinessRuleException.class, () -> authService.register("shervin", "anotherPass1"));
        assertThrows(ValidationException.class, () -> authService.register("ali", "1234567"));
        assertThrows(ValidationException.class, () -> authService.register("   ", "password123"));

        User loggedIn = authService.login("  shervin ", "password123");
        assertEquals(u1.getId(), loggedIn.getId());
        assertThrows(AuthenticationException.class, () -> authService.login("shervin", "wrongpass"));
        assertThrows(AuthenticationException.class, () -> authService.login("nobody", "password123"));
    }

    @Test
    @DisplayName("US 4, 5, 6: Create/view/delete lists with ownership isolation and non-empty guard")
    void listStories() {
        User u1 = authService.register("alice", "password123");
        User u2 = authService.register("bob", "password123");

        assertTrue(listService.getUserLists(u1.getId()).isEmpty());

        TodoList work = listService.createList(u1.getId(), "  دانشگاه  ");
        TodoList bobWork = listService.createList(u2.getId(), "دانشگاه");
        assertNotEquals(work.getId(), bobWork.getId());
        assertThrows(BusinessRuleException.class, () -> listService.createList(u1.getId(), "دانشگاه"));
        assertThrows(ValidationException.class, () -> listService.createList(u1.getId(), "a".repeat(41)));

        TodoList emptyList = listService.createList(u1.getId(), "شخصی");
        List<TodoListSummary> summaries = listService.getUserLists(u1.getId());
        assertEquals(2, summaries.size());
        assertEquals(0, summaries.get(1).getPendingTaskCount());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> listService.deleteList(u1.getId(), bobWork.getId()));
        assertEquals("مورد یافت نشد", ex.getMessage());

        Task t = taskService.addTask(u1.getId(), work.getId(), "تمرین ۱", Priority.HIGH, LocalDate.now());
        taskService.changeTaskStatus(u1.getId(), t.getId(), TaskStatus.DONE);
        assertThrows(BusinessRuleException.class, () -> listService.deleteList(u1.getId(), work.getId()));

        listService.deleteList(u1.getId(), emptyList.getId());
        assertEquals(1, listService.getUserLists(u1.getId()).size());
    }

    @Test
    @DisplayName("US 7-11: Add, view, atomic edit, status toggle, and confirmed delete")
    void taskStories() {
        User u1 = authService.register("alice", "password123");
        User u2 = authService.register("bob", "password123");
        TodoList list = listService.createList(u1.getId(), "کارهای روزانه");
        LocalDate today = LocalDate.now();

        Task t1 = taskService.addTask(u1.getId(), list.getId(), "خرید کتاب", Priority.MEDIUM, null);
        Task t2 = taskService.addTask(u1.getId(), list.getId(), "خرید کتاب", Priority.LOW, today.plusDays(2));
        assertEquals(TaskStatus.NOT_DONE, t1.getStatus());
        assertNull(t1.getDueDate());
        assertThrows(ValidationException.class,
                () -> taskService.addTask(u1.getId(), list.getId(), "x".repeat(81), Priority.LOW, null));
        assertThrows(ValidationException.class,
                () -> taskService.addTask(u1.getId(), list.getId(), "گذشته", Priority.LOW, today.minusDays(1)));
        assertThrows(ResourceNotFoundException.class,
                () -> taskService.getTasksInList(u2.getId(), list.getId()));

        assertEquals(2, taskService.getTasksInList(u1.getId(), list.getId()).size());
        assertEquals(2, listService.getUserLists(u1.getId()).get(0).getPendingTaskCount());

        // Atomic edit: valid title + invalid past dueDate must leave t2 unchanged
        assertThrows(ValidationException.class, () ->
                taskService.editTask(u1.getId(), t2.getId(), "عنوان جدید", Priority.HIGH,
                        DueDateUpdate.set(today.minusDays(1))));
        assertEquals("خرید کتاب", taskService.getTaskDetails(u1.getId(), t2.getId()).getTitle());
        assertEquals(Priority.LOW, taskService.getTaskDetails(u1.getId(), t2.getId()).getPriority());
        assertEquals(today.plusDays(2), taskService.getTaskDetails(u1.getId(), t2.getId()).getDueDate());

        // Valid edit including clearing dueDate
        Task edited = taskService.editTask(u1.getId(), t2.getId(), "مطالعه کتاب", Priority.HIGH, DueDateUpdate.clear());
        assertEquals("مطالعه کتاب", edited.getTitle());
        assertNull(edited.getDueDate());

        // Status toggle and rejection of same status
        assertThrows(BusinessRuleException.class,
                () -> taskService.changeTaskStatus(u1.getId(), t1.getId(), TaskStatus.NOT_DONE));
        taskService.changeTaskStatus(u1.getId(), t1.getId(), TaskStatus.DONE);
        assertEquals(1, listService.getUserLists(u1.getId()).get(0).getPendingTaskCount());
        assertThrows(BusinessRuleException.class,
                () -> taskService.editTask(u1.getId(), t1.getId(), "تغییر", Priority.LOW, DueDateUpdate.keep()));

        // Delete cancel vs confirm
        assertFalse(taskService.deleteTask(u1.getId(), t1.getId(), false));
        assertEquals(2, taskService.getTasksInList(u1.getId(), list.getId()).size());
        assertTrue(taskService.deleteTask(u1.getId(), t1.getId(), true));
        assertEquals(1, taskService.getTasksInList(u1.getId(), list.getId()).size());
    }

    @Test
    @DisplayName("US 12: Overdue tasks filtered to NOT_DONE before today, sorted by dueDate asc then id asc")
    void overdueStory() {
        User u1 = authService.register("alice", "password123");
        TodoList l1 = listService.createList(u1.getId(), "فهرست الف");
        TodoList l2 = listService.createList(u1.getId(), "فهرست ب");
        LocalDate today = LocalDate.now();

        Task t1 = Task.restore(store.nextTaskId(), l1.getId(), u1.getId(), "عقب‌افتاده ۱",
                Priority.HIGH, today.minusDays(2), TaskStatus.NOT_DONE, LocalDateTime.now());
        Task t2 = Task.restore(store.nextTaskId(), l2.getId(), u1.getId(), "عقب‌افتاده ۲",
                Priority.LOW, today.minusDays(5), TaskStatus.NOT_DONE, LocalDateTime.now());
        Task t3 = Task.restore(store.nextTaskId(), l1.getId(), u1.getId(), "عقب‌افتاده ۳",
                Priority.MEDIUM, today.minusDays(2), TaskStatus.NOT_DONE, LocalDateTime.now());
        Task t4 = Task.restore(store.nextTaskId(), l1.getId(), u1.getId(), "انجام‌شده قدیمی",
                Priority.HIGH, today.minusDays(10), TaskStatus.DONE, LocalDateTime.now());
        Task t5 = Task.restore(store.nextTaskId(), l2.getId(), u1.getId(), "امروز",
                Priority.MEDIUM, today, TaskStatus.NOT_DONE, LocalDateTime.now());

        for (Task t : List.of(t1, t2, t3, t4, t5)) {
            store.tasks.put(t.getId(), t);
        }

        List<OverdueTaskItem> overdue = taskService.getOverdueTasks(u1.getId());
        assertEquals(3, overdue.size());
        assertEquals(t2.getId(), overdue.get(0).getTaskId());
        assertEquals("فهرست ب", overdue.get(0).getListName());
        assertEquals(t1.getId(), overdue.get(1).getTaskId());
        assertEquals(t3.getId(), overdue.get(2).getTaskId());
    }
}
