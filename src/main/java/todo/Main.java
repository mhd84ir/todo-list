package todo;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import todo.cli.ConsoleApp;
import todo.cli.ConsoleIO;
import todo.repository.TaskListRepository;
import todo.repository.TaskRepository;
import todo.repository.UserRepository;
import todo.repository.memory.InMemoryTaskListRepository;
import todo.repository.memory.InMemoryTaskRepository;
import todo.repository.memory.InMemoryUserRepository;
import todo.service.AccountService;
import todo.service.Session;
import todo.service.TaskListService;
import todo.service.TaskService;
import todo.service.impl.DefaultAccountService;
import todo.service.impl.DefaultTaskListService;
import todo.service.impl.DefaultTaskService;
import todo.service.impl.StorageFailureTranslator;

/**
 * Startup and composition root: the only place that knows the concrete classes. It creates the repositories, hands
 * them to the services through their constructors and hands the services to the console.
 */
public final class Main {

    private Main() {
    }

    /** Runs the application with in-memory storage on the given streams and clock (used by tests and scripts). */
    public static void run(InputStream input, PrintStream output, Clock clock) {
        run(input, output, clock, new InMemoryUserRepository(), new InMemoryTaskListRepository(),
                new InMemoryTaskRepository());
    }

    /** Runs the application on the given repositories; another storage can be plugged in here. */
    public static void run(InputStream input, PrintStream output, Clock clock, UserRepository users,
                           TaskListRepository lists, TaskRepository tasks) {
        Session session = new Session();
        AccountService accounts = StorageFailureTranslator.wrap(AccountService.class,
                new DefaultAccountService(session, users));
        TaskListService listService = StorageFailureTranslator.wrap(TaskListService.class,
                new DefaultTaskListService(session, lists, tasks));
        TaskService taskService = StorageFailureTranslator.wrap(TaskService.class,
                new DefaultTaskService(session, lists, tasks, clock));
        BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
        new ConsoleApp(new ConsoleIO(reader, output), accounts, listService, taskService).run();
    }

    /** The system property {@code todo.today} (yyyy-MM-dd) fixes today's date, which is used for repeatable runs. */
    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        run(System.in, out, clockFor(System.getProperty("todo.today")));
    }

    private static Clock clockFor(String fixedDate) {
        if (fixedDate == null || fixedDate.isBlank()) {
            return Clock.systemDefaultZone();
        }
        ZoneId zone = ZoneId.systemDefault();
        return Clock.fixed(LocalDate.parse(fixedDate.trim()).atStartOfDay(zone).toInstant(), zone);
    }
}
