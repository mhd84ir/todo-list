package todo.service.impl;

import java.util.ArrayList;
import java.util.List;
import todo.model.Task;
import todo.model.TaskList;
import todo.model.User;
import todo.repository.TaskListRepository;
import todo.repository.TaskRepository;
import todo.service.ConflictException;
import todo.service.ListSummary;
import todo.service.OperationNotAllowedException;
import todo.service.Session;
import todo.service.TaskListService;
import todo.service.ValidationException;

/** The rules of the list stories (4 to 6), on top of the repositories and the {@link Session}. */
public class DefaultTaskListService implements TaskListService {

    private static final int MAX_NAME_LENGTH = 40;

    private final Session session;
    private final TaskListRepository lists;
    private final TaskRepository tasks;
    private final OwnedItems owned;

    public DefaultTaskListService(Session session, TaskListRepository lists, TaskRepository tasks) {
        this.session = session;
        this.lists = lists;
        this.tasks = tasks;
        this.owned = new OwnedItems(lists, tasks);
    }

    @Override
    public TaskList createList(String rawName) {
        User user = session.requireUser();
        String name = rawName == null ? "" : rawName.trim();
        if (name.isEmpty()) {
            throw new ValidationException("نام فهرست الزامی است");
        }
        if (name.length() > MAX_NAME_LENGTH) {
            throw new ValidationException("نام فهرست نباید بیش از ۴۰ نویسه باشد");
        }
        if (lists.findByOwnerAndName(user, name).isPresent()) {
            throw new ConflictException("فهرستی با این نام قبلاً ساخته‌اید");
        }
        TaskList list = new TaskList(lists.nextId(), name, user);
        lists.add(list);
        return list;
    }

    @Override
    public List<ListSummary> viewLists() {
        User user = session.requireUser();
        List<ListSummary> result = new ArrayList<>();
        for (TaskList list : lists.findByOwner(user)) {
            int notDone = (int) tasks.findByList(list).stream().filter(task -> !task.isDone()).count();
            result.add(new ListSummary(list, notDone));
        }
        return result;
    }

    @Override
    public void deleteList(int listId) {
        User user = session.requireUser();
        TaskList list = owned.list(user, listId);
        List<Task> inList = tasks.findByList(list);
        if (!inList.isEmpty()) {
            throw new OperationNotAllowedException(
                    "فهرست خالی نیست؛ ابتدا همه‌ی کارهای آن (حتی کارهای انجام‌شده) را حذف کنید");
        }
        lists.remove(list);
    }
}
