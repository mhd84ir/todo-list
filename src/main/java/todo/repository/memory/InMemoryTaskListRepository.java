package todo.repository.memory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import todo.model.TaskList;
import todo.model.User;
import todo.repository.TaskListRepository;

/** Keeps the lists in a map (ordered by id, because ids only grow) for as long as the program runs. */
public class InMemoryTaskListRepository implements TaskListRepository {

    private final Map<Integer, TaskList> lists = new LinkedHashMap<>();
    private int lastId = 0;

    @Override
    public int nextId() {
        return ++lastId;
    }

    @Override
    public Optional<TaskList> findById(int id) {
        return Optional.ofNullable(lists.get(id));
    }

    @Override
    public List<TaskList> findByOwner(User owner) {
        List<TaskList> result = new ArrayList<>();
        for (TaskList list : lists.values()) {
            if (list.isOwnedBy(owner)) {
                result.add(list);
            }
        }
        return result;
    }

    @Override
    public Optional<TaskList> findByOwnerAndName(User owner, String name) {
        for (TaskList list : lists.values()) {
            if (list.isOwnedBy(owner) && list.getName().equals(name)) {
                return Optional.of(list);
            }
        }
        return Optional.empty();
    }

    @Override
    public void add(TaskList list) {
        lists.put(list.getId(), list);
    }

    @Override
    public void remove(TaskList list) {
        lists.remove(list.getId());
    }
}
