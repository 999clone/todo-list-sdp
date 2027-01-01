package org.example.service;

import org.example.model.entity.Task;
import org.example.model.entity.TodoList;
import org.example.model.entity.User;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Initial (v1) concrete in-memory store holding users, lists, and tasks together.
 * Refactored away in Stage 3 into segregated repository interfaces (ISP & DIP).
 */
public class InMemoryDataStore {
    public final Map<Long, User> users = new LinkedHashMap<>();
    public final Map<Long, TodoList> lists = new LinkedHashMap<>();
    public final Map<Long, Task> tasks = new LinkedHashMap<>();

    private final AtomicLong userIdSeq = new AtomicLong(1);
    private final AtomicLong listIdSeq = new AtomicLong(1);
    private final AtomicLong taskIdSeq = new AtomicLong(1);

    public long nextUserId() {
        return userIdSeq.getAndIncrement();
    }

    public long nextListId() {
        return listIdSeq.getAndIncrement();
    }

    public long nextTaskId() {
        return taskIdSeq.getAndIncrement();
    }
}
