package org.example;

import org.example.cli.ConsoleApp;
import org.example.cli.InputHelper;
import org.example.service.AuthService;
import org.example.service.InMemoryDataStore;
import org.example.service.TaskService;
import org.example.service.TodoListService;

import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Application entry point for the initial (v1) implementation.
 */
public class Main {
    public static void main(String[] args) {
        InMemoryDataStore dataStore = new InMemoryDataStore();
        AuthService authService = new AuthService(dataStore);
        TodoListService listService = new TodoListService(dataStore);
        TaskService taskService = new TaskService(dataStore);
        InputHelper inputHelper = new InputHelper(new Scanner(System.in, StandardCharsets.UTF_8));
        ConsoleApp app = new ConsoleApp(authService, listService, taskService, inputHelper);
        app.run();
    }
}
