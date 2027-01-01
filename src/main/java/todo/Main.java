package todo;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import todo.service.AccountService;
import todo.service.TodoService;
import todo.ui.ConsoleUI;

/** Starts the application: builds the services and the console UI and runs the menu. */
public final class Main {

    private Main() {
    }

    /**
     * Runs the whole application on the given streams and clock. The tests and the version comparison call this
     * instead of {@link #main}, so they can feed input, capture output and fix the date.
     */
    public static void run(InputStream input, PrintStream output, Clock clock) {
        AccountService accounts = new AccountService();
        TodoService todo = new TodoService(clock);
        BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
        new ConsoleUI(reader, output, accounts, todo).run();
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
