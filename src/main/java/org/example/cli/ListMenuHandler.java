package org.example.cli;

import org.example.model.entity.TodoList;
import org.example.service.TodoListService;

import java.util.Objects;

/**
 * CLI action handler for list management use cases: create (US 4), view (US 5), delete (US 6) (SRP).
 */
public class ListMenuHandler {
    private final TodoListService listService;
    private final InputHelper input;
    private final ConsoleView view;

    public ListMenuHandler(TodoListService listService, InputHelper input, ConsoleView view) {
        this.listService = Objects.requireNonNull(listService, "listService must not be null");
        this.input = Objects.requireNonNull(input, "input must not be null");
        this.view = Objects.requireNonNull(view, "view must not be null");
    }

    public void createList(long userId) {
        String name = input.readLine("نام فهرست (۱ تا ۴۰ نویسه): ");
        TodoList created = listService.createList(userId, name);
        view.showMessage("فهرست با شناسه " + created.getId() + " ایجاد شد.");
    }

    public void viewLists(long userId) {
        view.showListSummaries(listService.getUserLists(userId));
    }

    public void deleteList(long userId) {
        long listId = input.readLong("شناسه فهرست برای حذف: ");
        listService.deleteList(userId, listId);
        view.showMessage("فهرست با موفقیت حذف شد.");
    }
}
