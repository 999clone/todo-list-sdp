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
import org.example.service.security.PasswordHasher;
import org.example.service.security.SaltedSha256PasswordHasher;
import org.example.service.sorting.OverdueDueDateThenIdSortStrategy;
import org.example.service.sorting.TaskSortStrategy;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.List;
import java.util.Scanner;

/**
 * Composition Root for the refactored To Do List application (DIP wiring).
 * This is the single place that instantiates concrete repository, security, sorting, and CLI classes.
 */
public class Main {
    public static void main(String[] args) {
        Clock clock = Clock.systemDefaultZone();

        // Data Access Layer (concrete in-memory implementations behind interfaces)
        UserRepository userRepository = new InMemoryUserRepository();
        TodoListRepository listRepository = new InMemoryTodoListRepository();
        TaskRepository taskRepository = new InMemoryTaskRepository();

        // Service Adapters (OCP & DIP)
        PasswordHasher passwordHasher = new SaltedSha256PasswordHasher();
        TaskSortStrategy overdueSortStrategy = new OverdueDueDateThenIdSortStrategy();

        // Application Layer (Services receive abstractions via constructor injection)
        AuthService authService = new AuthService(userRepository, passwordHasher, clock);
        TodoListService listService = new TodoListService(listRepository, taskRepository, clock);
        TaskService taskService = new TaskService(taskRepository, listRepository, overdueSortStrategy, clock);

        // Presentation Layer (CLI depends only on services, never on repositories)
        InputHelper inputHelper = new InputHelper(new Scanner(System.in, StandardCharsets.UTF_8));
        ConsoleView view = new ConsoleView();
        SessionContext sessionContext = new SessionContext();

        GuestMenuHandler guestMenu = new GuestMenuHandler(authService, inputHelper, view);
        ListMenuHandler listMenu = new ListMenuHandler(listService, inputHelper, view);
        TaskMenuHandler taskMenu = new TaskMenuHandler(taskService, inputHelper, view);
        AuthenticatedMenuHandler userMenu = new AuthenticatedMenuHandler(listMenu, taskMenu, inputHelper, view);

        ConsoleApp app = new ConsoleApp(List.of(guestMenu, userMenu), sessionContext, view);
        app.run();
    }
}
