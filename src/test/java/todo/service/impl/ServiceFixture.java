package todo.service.impl;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import todo.repository.memory.InMemoryTaskListRepository;
import todo.repository.memory.InMemoryTaskRepository;
import todo.repository.memory.InMemoryUserRepository;
import todo.service.AccountService;
import todo.service.Session;
import todo.service.TaskListService;
import todo.service.TaskService;

/** The three services on fresh in-memory repositories, with today fixed at {@link #TODAY}. */
final class ServiceFixture {

    static final LocalDate TODAY = LocalDate.of(2026, 3, 10);

    final Session session = new Session();
    final InMemoryUserRepository users = new InMemoryUserRepository();
    final InMemoryTaskListRepository lists = new InMemoryTaskListRepository();
    final InMemoryTaskRepository tasks = new InMemoryTaskRepository();
    final AccountService accounts = new DefaultAccountService(session, users);
    final TaskListService listService = new DefaultTaskListService(session, lists, tasks);
    final TaskService taskService = new DefaultTaskService(session, lists, tasks,
            Clock.fixed(Instant.parse("2026-03-10T09:00:00Z"), ZoneOffset.UTC));

    /** Registers the user (if needed) and logs in. */
    void loginAs(String username) {
        if (users.findByUsername(username).isEmpty()) {
            accounts.register(username, "secret12");
        }
        accounts.login(username, "secret12");
    }
}
