package org.example;

import org.example.cli.InputHelper;
import org.example.model.entity.Task;
import org.example.model.entity.TodoList;
import org.example.model.entity.User;
import org.example.model.enums.Priority;
import org.example.model.enums.TaskStatus;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.ResourceNotFoundException;
import org.example.model.exception.ValidationException;
import org.example.model.value.DueDateUpdate;
import org.example.model.value.OverdueTaskItem;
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
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskServiceTest {
    private static final LocalDate TODAY = LocalDate.of(2027, 1, 1);
    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2027-01-01T08:00:00Z"), ZoneOffset.UTC);

    private TaskRepository taskRepo;
    private TodoListService listService;
    private TaskService taskService;
    private User alice;
    private User bob;
    private TodoList workList;
    private TodoList studyList;

    @BeforeEach
    void setUp() {
        TodoListRepository listRepo = new InMemoryTodoListRepository();
        taskRepo = new InMemoryTaskRepository();
        AuthService authService = new AuthService(new InMemoryUserRepository(), new SaltedSha256PasswordHasher(), FIXED_CLOCK);
        listService = new TodoListService(listRepo, taskRepo, FIXED_CLOCK);
        taskService = new TaskService(taskRepo, listRepo, new OverdueDueDateThenIdSortStrategy(), FIXED_CLOCK);

        alice = authService.register("alice", "password123");
        bob = authService.register("bob", "password123");
        workList = listService.createList(alice.getId(), "کار");
        studyList = listService.createList(alice.getId(), "درس");
    }

    @Test
    @DisplayName("US 7 & US 8: Validates title 1..80, allows duplicate titles, optional due date >= today, strict date parsing")
    void addAndViewTasks() {
        assertTrue(taskService.getTasksInList(alice.getId(), workList.getId()).isEmpty());

        // Failed creation must NOT consume a task id
        assertThrows(ValidationException.class,
                () -> taskService.addTask(alice.getId(), workList.getId(), "   ", Priority.LOW, null));
        assertThrows(ValidationException.class,
                () -> taskService.addTask(alice.getId(), workList.getId(), "دیروز", Priority.LOW, TODAY.minusDays(1)));
        assertThrows(ValidationException.class,
                () -> taskService.addTask(alice.getId(), workList.getId(), "ناقص", null, null));

        Task t1 = taskService.addTask(alice.getId(), workList.getId(), "  مرور جزوه  ", Priority.HIGH, TODAY);
        assertEquals(1L, t1.getId(), "First valid task must keep id 1 after rejected attempts");
        Task t2 = taskService.addTask(alice.getId(), workList.getId(), "مرور جزوه", Priority.LOW, null);
        Task t3 = taskService.addTask(alice.getId(), workList.getId(), "😀".repeat(80), Priority.MEDIUM, TODAY.plusDays(3));

        assertEquals("مرور جزوه", t1.getTitle());
        assertEquals(TaskStatus.NOT_DONE, t1.getStatus());
        assertEquals(TODAY, t1.getDueDate());
        assertNull(t2.getDueDate());
        assertEquals(80, t3.getTitle().codePointCount(0, t3.getTitle().length()));
        assertNotEquals(t1.getId(), t2.getId());

        assertThrows(ValidationException.class,
                () -> taskService.addTask(alice.getId(), workList.getId(), "😀".repeat(81), Priority.LOW, null));
        assertThrows(ValidationException.class,
                () -> taskService.addTask(alice.getId(), workList.getId(), "x".repeat(81), Priority.LOW, null));
        assertThrows(ValidationException.class, () -> InputHelper.parseStrictDate("2027-02-29"));
        assertEquals(LocalDate.of(2028, 2, 29), InputHelper.parseStrictDate("2028-02-29"));

        assertThrows(ResourceNotFoundException.class,
                () -> taskService.addTask(bob.getId(), workList.getId(), "سرقت", Priority.LOW, null));
        assertThrows(ResourceNotFoundException.class,
                () -> taskService.getTasksInList(bob.getId(), workList.getId()));
    }

    @Test
    @DisplayName("US 9: Atomic edit on NOT_DONE only; clearing due date allowed; invalid field keeps all fields unchanged")
    void editTaskAtomicityAndRules() {
        Task task = taskService.addTask(alice.getId(), workList.getId(), "اولیه", Priority.LOW, TODAY.plusDays(4));

        // Valid title + valid priority + invalid past dueDate -> zero fields modified
        assertThrows(ValidationException.class, () ->
                taskService.editTask(alice.getId(), task.getId(), "عنوان معتبر جدید", Priority.HIGH,
                        DueDateUpdate.set(TODAY.minusDays(1))));
        Task afterRejected = taskService.getTaskDetails(alice.getId(), task.getId());
        assertEquals("اولیه", afterRejected.getTitle());
        assertEquals(Priority.LOW, afterRejected.getPriority());
        assertEquals(TODAY.plusDays(4), afterRejected.getDueDate());

        // Clear due date and keep title/priority
        Task cleared = taskService.editTask(alice.getId(), task.getId(), null, null, DueDateUpdate.clear());
        assertEquals("اولیه", cleared.getTitle());
        assertNull(cleared.getDueDate());

        // Full valid update
        Task updated = taskService.editTask(alice.getId(), task.getId(), "نهایی", Priority.HIGH, DueDateUpdate.set(TODAY));
        assertEquals("نهایی", updated.getTitle());
        assertEquals(Priority.HIGH, updated.getPriority());
        assertEquals(TODAY, updated.getDueDate());

        // Done task cannot be edited
        taskService.changeTaskStatus(alice.getId(), task.getId(), TaskStatus.DONE);
        assertThrows(BusinessRuleException.class, () ->
                taskService.editTask(alice.getId(), task.getId(), "تغییر", Priority.MEDIUM, DueDateUpdate.keep()));
    }

    @Test
    @DisplayName("US 10 & US 11: Rejects same status; allows undo; deletes in either status only when confirmed")
    void statusAndDeleteRules() {
        Task task = taskService.addTask(alice.getId(), workList.getId(), "ارسال تمرین", Priority.HIGH, TODAY);

        assertThrows(BusinessRuleException.class,
                () -> taskService.changeTaskStatus(alice.getId(), task.getId(), TaskStatus.NOT_DONE));
        taskService.changeTaskStatus(alice.getId(), task.getId(), TaskStatus.DONE);
        assertEquals(0, listService.getUserLists(alice.getId()).get(0).getPendingTaskCount());
        assertThrows(BusinessRuleException.class,
                () -> taskService.changeTaskStatus(alice.getId(), task.getId(), TaskStatus.DONE));

        // Cancel delete leaves task intact
        assertFalse(taskService.deleteTask(alice.getId(), task.getId(), false));
        assertEquals(1, taskService.getTasksInList(alice.getId(), workList.getId()).size());

        // Flip back to NOT_DONE then confirm delete
        taskService.changeTaskStatus(alice.getId(), task.getId(), TaskStatus.NOT_DONE);
        assertEquals(1, listService.getUserLists(alice.getId()).get(0).getPendingTaskCount());
        assertTrue(taskService.deleteTask(alice.getId(), task.getId(), true));
        assertTrue(taskService.getTasksInList(alice.getId(), workList.getId()).isEmpty());

        // Also allowed to delete DONE task when confirmed
        Task doneTask = taskService.addTask(alice.getId(), workList.getId(), "کار تمام‌شده", Priority.LOW, null);
        taskService.changeTaskStatus(alice.getId(), doneTask.getId(), TaskStatus.DONE);
        assertTrue(taskService.deleteTask(alice.getId(), doneTask.getId(), true));
        assertTrue(taskService.getTasksInList(alice.getId(), workList.getId()).isEmpty());

        // Unauthorized access returns unified message
        Task aliceTask = taskService.addTask(alice.getId(), workList.getId(), "شخصی", Priority.LOW, null);
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> taskService.deleteTask(bob.getId(), aliceTask.getId(), true));
        assertEquals("مورد یافت نشد", ex.getMessage());
    }

    @Test
    @DisplayName("US 12: Lists only NOT_DONE tasks due before today across all lists, sorted oldest dueDate then id asc")
    void overdueSortingAndFiltering() {
        assertTrue(taskService.getOverdueTasks(alice.getId()).isEmpty());

        Task t1 = taskRepo.save(Task.restore(taskRepo.nextId(), workList.getId(), alice.getId(),
                "کار دو روز پیش اول", Priority.HIGH, TODAY.minusDays(2), TaskStatus.NOT_DONE, LocalDateTime.now(FIXED_CLOCK)));
        Task t2 = taskRepo.save(Task.restore(taskRepo.nextId(), studyList.getId(), alice.getId(),
                "کار پنج روز پیش", Priority.LOW, TODAY.minusDays(5), TaskStatus.NOT_DONE, LocalDateTime.now(FIXED_CLOCK)));
        Task t3 = taskRepo.save(Task.restore(taskRepo.nextId(), workList.getId(), alice.getId(),
                "کار دو روز پیش دوم", Priority.MEDIUM, TODAY.minusDays(2), TaskStatus.NOT_DONE, LocalDateTime.now(FIXED_CLOCK)));
        // Excluded cases: DONE overdue, due today, due future, no due date, other user's task
        taskRepo.save(Task.restore(taskRepo.nextId(), workList.getId(), alice.getId(),
                "انجام‌شده قدیمی", Priority.HIGH, TODAY.minusDays(10), TaskStatus.DONE, LocalDateTime.now(FIXED_CLOCK)));
        taskRepo.save(Task.restore(taskRepo.nextId(), workList.getId(), alice.getId(),
                "امروز", Priority.MEDIUM, TODAY, TaskStatus.NOT_DONE, LocalDateTime.now(FIXED_CLOCK)));
        taskRepo.save(Task.restore(taskRepo.nextId(), workList.getId(), alice.getId(),
                "آینده", Priority.LOW, TODAY.plusDays(1), TaskStatus.NOT_DONE, LocalDateTime.now(FIXED_CLOCK)));
        taskRepo.save(Task.restore(taskRepo.nextId(), workList.getId(), alice.getId(),
                "بدون مهلت", Priority.LOW, null, TaskStatus.NOT_DONE, LocalDateTime.now(FIXED_CLOCK)));
        TodoList bobList = listService.createList(bob.getId(), "فهرست باب");
        taskRepo.save(Task.restore(taskRepo.nextId(), bobList.getId(), bob.getId(),
                "عقب‌افتاده باب", Priority.HIGH, TODAY.minusDays(7), TaskStatus.NOT_DONE, LocalDateTime.now(FIXED_CLOCK)));

        List<OverdueTaskItem> overdue = taskService.getOverdueTasks(alice.getId());
        assertEquals(3, overdue.size());
        assertEquals(t2.getId(), overdue.get(0).getTaskId());
        assertEquals("درس", overdue.get(0).getListName());
        assertEquals(t1.getId(), overdue.get(1).getTaskId());
        assertEquals("کار", overdue.get(1).getListName());
        assertEquals(t3.getId(), overdue.get(2).getTaskId());
    }
}
