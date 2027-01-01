package todo;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;
import todo.model.Task;
import todo.model.TaskList;
import todo.model.User;
import todo.repository.DataAccessException;
import todo.repository.TaskListRepository;
import todo.repository.TaskRepository;
import todo.repository.UserRepository;
import todo.repository.memory.InMemoryTaskListRepository;
import todo.repository.memory.InMemoryTaskRepository;
import todo.repository.memory.InMemoryUserRepository;

/**
 * A repository that fails must make the console say so, must not be confused with "nothing found", and must not
 * change any data. The failures are injected by subclasses of the in-memory repositories.
 */
class StorageFailureTest {

    private static final String STORAGE_ERROR = "خطای دسترسی به داده‌ها؛ عملیات انجام نشد";
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-03-10T09:00:00Z"), ZoneOffset.UTC);

    private static String run(String input, UserRepository users, TaskListRepository lists, TaskRepository tasks) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        Main.run(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)), out, CLOCK, users, lists, tasks);
        return bytes.toString(StandardCharsets.UTF_8);
    }

    private static String lines(String... lines) {
        return String.join("\n", lines) + "\n";
    }

    private static final String REGISTER_AND_LOGIN = lines("1", "ali", "secret12", "2", "ali", "secret12");

    @Test
    void failedRegistrationIsReportedAndStoresNothing() {
        UserRepository users = new InMemoryUserRepository() {
            @Override
            public void add(User user) {
                throw new DataAccessException("disk full");
            }
        };
        String output = run(lines("1", "ali", "secret12", "2", "ali", "secret12", "0"),
                users, new InMemoryTaskListRepository(), new InMemoryTaskRepository());
        assertTrue(output.contains(STORAGE_ERROR));
        assertTrue(output.contains("نام کاربری یا رمز عبور نادرست است"), "the user must not exist afterwards");
        assertFalse(output.contains("ثبت‌نام با موفقیت"));
    }

    @Test
    void failedListCreationIsReportedAndLeavesTheListsUnchanged() {
        TaskListRepository lists = new InMemoryTaskListRepository() {
            @Override
            public void add(TaskList list) {
                throw new DataAccessException("disk full");
            }
        };
        String output = run(REGISTER_AND_LOGIN + lines("1", "خرید", "2", "0"),
                new InMemoryUserRepository(), lists, new InMemoryTaskRepository());
        assertTrue(output.contains(STORAGE_ERROR));
        assertTrue(output.contains("هنوز فهرستی ندارید"));
    }

    @Test
    void aReadFailureIsNotShownAsAnEmptyResult() {
        TaskListRepository lists = new InMemoryTaskListRepository() {
            @Override
            public List<TaskList> findByOwner(User owner) {
                throw new DataAccessException("cannot read");
            }
        };
        String output = run(REGISTER_AND_LOGIN + lines("2", "0"),
                new InMemoryUserRepository(), lists, new InMemoryTaskRepository());
        assertTrue(output.contains(STORAGE_ERROR));
        assertFalse(output.contains("هنوز فهرستی ندارید"), "a failure must not look like an empty list of lists");
    }

    @Test
    void aTaskReadFailureIsNotShownAsAnEmptyList() {
        TaskRepository tasks = new InMemoryTaskRepository() {
            @Override
            public List<Task> findByList(TaskList list) {
                throw new DataAccessException("cannot read");
            }
        };
        String output = run(REGISTER_AND_LOGIN + lines("1", "خرید", "5", "1", "0"),
                new InMemoryUserRepository(), new InMemoryTaskListRepository(), tasks);
        assertTrue(output.contains(STORAGE_ERROR));
        assertFalse(output.contains("این فهرست کاری ندارد"));
    }

    @Test
    void aTaskWriteFailureLeavesTheTaskUnsaved() {
        TaskRepository tasks = new InMemoryTaskRepository() {
            @Override
            public void add(Task task) {
                throw new DataAccessException("disk full");
            }
        };
        String output = run(REGISTER_AND_LOGIN + lines("1", "خرید", "4", "1", "شیر", "کم", "", "5", "1", "0"),
                new InMemoryUserRepository(), new InMemoryTaskListRepository(), tasks);
        assertTrue(output.contains(STORAGE_ERROR));
        assertTrue(output.contains("این فهرست کاری ندارد"), "the failed task must not have been stored");
    }
}
