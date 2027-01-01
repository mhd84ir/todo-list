package todo.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.Test;
import todo.model.PasswordHash;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskList;
import todo.model.TaskStatus;
import todo.model.User;

/**
 * Builds the objects of the object diagram through the real services and compares their state, value by value, with
 * src/test/resources/object-diagram.txt. The diagram generator (docs/tools/gen_object_diagram.py) draws its figure
 * from the same file, so the figure shows exactly what the code produces.
 *
 * <p>To write the file again after a deliberate change: {@code mvn -o test -Dtodo.record=true}.
 */
class ObjectDiagramStateTest {

    private static final Path EXPECTED = Path.of("src", "test", "resources", "object-diagram.txt");

    private final ServiceFixture f = new ServiceFixture();

    private void buildTheScenario() {
        f.loginAs("ali");
        int shopping = f.listService.createList("خرید").getId();
        int university = f.listService.createList("دانشگاه").getId();
        f.taskService.addTask(shopping, "شیر", Priority.MEDIUM, ServiceFixture.TODAY.plusDays(2));
        int bread = f.taskService.addTask(shopping, "نان", Priority.HIGH, null).getId();
        f.taskService.changeStatus(bread, TaskStatus.DONE);
        f.taskService.addTask(university, "تمرین", Priority.LOW, ServiceFixture.TODAY.plusDays(10));
        f.accounts.logout();
        f.loginAs("sara");
        int work = f.listService.createList("کار").getId();
        f.taskService.addTask(work, "گزارش", Priority.MEDIUM, null);
    }

    private static Object read(Object target, String fieldName) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(target);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private String dump() {
        List<String> users = List.of("ali", "sara");
        StringBuilder out = new StringBuilder();
        List<TaskList> lists = new ArrayList<>();
        List<Task> tasks = new ArrayList<>();
        for (String name : users) {
            User user = f.users.findByUsername(name).orElseThrow();
            PasswordHash hash = (PasswordHash) read(user, "passwordHash");
            out.append("user|").append(name).append("|username=").append(user.getUsername())
                    .append("|passwordHash=hash:").append(name).append('\n');
            out.append("hash|").append(name).append("|salt=byte[").append(((byte[]) read(hash, "salt")).length)
                    .append("]|hash=byte[").append(((byte[]) read(hash, "hash")).length).append("]\n");
            lists.addAll(f.lists.findByOwner(user));
            tasks.addAll(f.tasks.findByOwner(user));
        }
        lists.sort(Comparator.comparingInt(TaskList::getId));
        tasks.sort(Comparator.comparingInt(Task::getId));
        for (TaskList list : lists) {
            out.append("list|").append(list.getId()).append("|id=").append(list.getId())
                    .append("|name=").append(list.getName()).append("|owner=").append(list.getOwner().getUsername()).append('\n');
        }
        for (Task task : tasks) {
            out.append("task|").append(task.getId()).append("|id=").append(task.getId())
                    .append("|list=").append(task.getList().getId()).append("|title=").append(task.getTitle())
                    .append("|priority=").append(task.getPriority()).append("|deadline=")
                    .append(task.getDeadline() == null ? "null" : task.getDeadline())
                    .append("|status=").append(task.getStatus()).append('\n');
        }
        return out.toString();
    }

    @Test
    void theObjectsHaveTheStateShownInTheObjectDiagram() throws IOException {
        buildTheScenario();
        String actual = dump();
        if (Boolean.getBoolean("todo.record")) {
            Files.writeString(EXPECTED, actual, StandardCharsets.UTF_8);
            return;
        }
        assertEquals(Files.readString(EXPECTED, StandardCharsets.UTF_8), actual);
    }
}
