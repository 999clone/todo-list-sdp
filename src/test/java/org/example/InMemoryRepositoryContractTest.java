package org.example;

import org.example.repository.TaskRepository;
import org.example.repository.TodoListRepository;
import org.example.repository.UserRepository;
import org.example.repository.inmemory.InMemoryTaskRepository;
import org.example.repository.inmemory.InMemoryTodoListRepository;
import org.example.repository.inmemory.InMemoryUserRepository;

/**
 * Executes the shared {@link RepositoryContractTest} suite against all in-memory implementations.
 */
class InMemoryRepositoryContractTest extends RepositoryContractTest {
    @Override
    protected UserRepository createUserRepository() {
        return new InMemoryUserRepository();
    }

    @Override
    protected TodoListRepository createTodoListRepository() {
        return new InMemoryTodoListRepository();
    }

    @Override
    protected TaskRepository createTaskRepository() {
        return new InMemoryTaskRepository();
    }
}
