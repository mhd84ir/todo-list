package todo;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import todo.repository.TaskListRepository;
import todo.repository.TaskRepository;
import todo.repository.UserRepository;
import todo.repository.memory.InMemoryTaskListRepository;
import todo.repository.memory.InMemoryTaskRepository;
import todo.repository.memory.InMemoryUserRepository;
import todo.cli.ConsoleApp;
import todo.cli.ConsoleIO;
import todo.service.AccountService;
import todo.service.Session;
import todo.service.TaskListService;
import todo.service.TaskService;
import todo.service.impl.DefaultAccountService;
import todo.service.impl.DefaultTaskListService;
import todo.service.impl.DefaultTaskService;

/** Starts the application: builds the services and the console UI and runs the menu. */
public final class Main {

    private Main() {
    }

    /**
     * Runs the whole application on the given streams and clock. The tests and the version comparison call this
     * instead of {@link #main}, so they can feed input, capture output and fix the date.
     */
    public static void run(InputStream input, PrintStream output, Clock clock) {
        UserRepository users = new InMemoryUserRepository();
        TaskListRepository lists = new InMemoryTaskListRepository();
        TaskRepository tasks = new InMemoryTaskRepository();
        Session session = new Session();
        AccountService accounts = new DefaultAccountService(session, users);
        TaskListService listService = new DefaultTaskListService(session, lists, tasks);
        TaskService taskService = new DefaultTaskService(session, lists, tasks, clock);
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
