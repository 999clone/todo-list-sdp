package org.example;

import org.example.model.entity.Task;
import org.example.model.entity.TodoList;
import org.example.model.entity.User;
import org.example.model.enums.Priority;
import org.example.model.enums.TaskStatus;
import org.example.model.value.Username;
import org.example.repository.TaskRepository;
import org.example.repository.TodoListRepository;
import org.example.repository.UserRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Abstract contract test suite verifying repository postconditions and LSP substitutability.
 * Any future persistent repository (JDBC/JSON/File) can subclass this test to verify compliance.
 */
public abstract class RepositoryContractTest {
    protected abstract UserRepository createUserRepository();
    protected abstract TodoListRepository createTodoListRepository();
    protected abstract TaskRepository createTaskRepository();

    @Test
    void userRepositoryEmptyVsSavedContract() {
        UserRepository repo = createUserRepository();
        assertEquals(Optional.empty(), repo.findById(999L));
        assertEquals(Optional.empty(), repo.findByUsername(new Username("missing")));
        assertFalse(repo.existsByUsername(new Username("missing")));

        long id1 = repo.nextId();
        long id2 = repo.nextId();
        assertTrue(id1 > 0 && id2 > id1);

        User saved = repo.save(new User(id1, new Username("Alice"), "salt:hash", LocalDateTime.of(2027, 1, 1, 9, 0)));
        assertEquals(Optional.of(saved), repo.findById(id1));
        assertEquals(Optional.of(saved), repo.findByUsername(new Username("alice")));
        assertTrue(repo.existsByUsername(new Username("  ALICE ")));
    }

    @Test
    void todoListRepositorySnapshotAndEmptyContract() {
        TodoListRepository repo = createTodoListRepository();
        assertEquals(Optional.empty(), repo.findById(123L));
        assertTrue(repo.findAllByOwnerId(1L).isEmpty());
        assertFalse(repo.deleteById(123L));

        long id = repo.nextId();
        TodoList list = new TodoList(id, 1L, "Work", LocalDateTime.of(2027, 1, 1, 9, 0));
        TodoList saved = repo.save(list);
        // External mutation must not alter persisted snapshot
        list.rename("MutatedOutside");
        saved.rename("MutatedReturn");
        assertEquals("Work", repo.findById(id).orElseThrow().getName());

        List<TodoList> owned = repo.findAllByOwnerId(1L);
        assertThrows(UnsupportedOperationException.class, () -> owned.add(list));
        assertTrue(repo.existsByOwnerIdAndCanonicalName(1L, "work"));
        assertTrue(repo.deleteById(id));
        assertEquals(Optional.empty(), repo.findById(id));
    }

    @Test
    void taskRepositorySnapshotCountAndEmptyContract() {
        TaskRepository repo = createTaskRepository();
        assertEquals(Optional.empty(), repo.findById(1L));
        assertTrue(repo.findByListIdAndOwnerId(1L, 1L).isEmpty());
        assertTrue(repo.findAllByOwnerId(1L).isEmpty());
        assertEquals(0L, repo.countByListId(1L));
        assertEquals(0L, repo.countByListIdAndStatus(1L, TaskStatus.NOT_DONE));
        assertFalse(repo.deleteById(1L));

        long id = repo.nextId();
        Task task = new Task(id, 10L, 1L, "Original", Priority.LOW, LocalDate.of(2027, 1, 5),
                LocalDate.of(2027, 1, 1), LocalDateTime.of(2027, 1, 1, 9, 0));
        repo.save(task);
        task.changeStatus(TaskStatus.DONE);
        assertEquals(TaskStatus.NOT_DONE, repo.findById(id).orElseThrow().getStatus(),
                "Mutating detached instance must not corrupt repository state");

        assertEquals(1L, repo.countByListId(10L));
        assertEquals(1L, repo.countByListIdAndStatus(10L, TaskStatus.NOT_DONE));
        assertEquals(0L, repo.countByListIdAndStatus(10L, TaskStatus.DONE));
        assertTrue(repo.deleteById(id));
        assertEquals(0L, repo.countByListId(10L));
    }
}
