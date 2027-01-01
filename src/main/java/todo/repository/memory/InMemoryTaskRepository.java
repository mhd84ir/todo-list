package todo.repository.memory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import todo.model.Task;
import todo.model.TaskList;
import todo.model.User;
import todo.repository.TaskRepository;

/** Keeps the tasks in a map (ordered by id, because ids only grow) for as long as the program runs. */
public class InMemoryTaskRepository implements TaskRepository {

    private final Map<Integer, Task> tasks = new LinkedHashMap<>();
    private int lastId = 0;

    @Override
    public int nextId() {
        return ++lastId;
    }

    @Override
    public Optional<Task> findById(int id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public List<Task> findByList(TaskList list) {
        List<Task> result = new ArrayList<>();
        for (Task task : tasks.values()) {
            if (task.getList().equals(list)) {
                result.add(task);
            }
        }
        return result;
    }

    @Override
    public List<Task> findByOwner(User owner) {
        List<Task> result = new ArrayList<>();
        for (Task task : tasks.values()) {
            if (task.isOwnedBy(owner)) {
                result.add(task);
            }
        }
        return result;
    }

    @Override
    public void add(Task task) {
        tasks.put(task.getId(), task);
    }

    @Override
    public void remove(Task task) {
        tasks.remove(task.getId());
    }
}
