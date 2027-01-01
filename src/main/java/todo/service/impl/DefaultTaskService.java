package todo.service.impl;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskList;
import todo.model.TaskStatus;
import todo.model.User;
import todo.repository.TaskListRepository;
import todo.repository.TaskRepository;
import todo.service.OperationNotAllowedException;
import todo.service.Session;
import todo.service.StatusChange;
import todo.service.TaskService;
import todo.service.ValidationException;

/** The rules of the task stories (7 to 12), on top of the repositories, the {@link Session} and a clock. */
public class DefaultTaskService implements TaskService {

    private static final int MAX_TITLE_LENGTH = 80;

    private final Session session;
    private final TaskRepository tasks;
    private final Clock clock;
    private final OwnedItems owned;

    public DefaultTaskService(Session session, TaskListRepository lists, TaskRepository tasks, Clock clock) {
        this.session = session;
        this.tasks = tasks;
        this.clock = clock;
        this.owned = new OwnedItems(lists, tasks);
    }

    @Override
    public Task addTask(int listId, String rawTitle, Priority priority, LocalDate deadline) {
        User user = session.requireUser();
        TaskList list = owned.list(user, listId);
        String title = validTitle(rawTitle);
        checkDeadline(deadline);
        Task task = new Task(tasks.nextId(), list, title, priority, deadline);
        tasks.add(task);
        return task;
    }

    @Override
    public List<Task> tasksOf(int listId) {
        User user = session.requireUser();
        return tasks.findByList(owned.list(user, listId));
    }

    @Override
    public Task findTask(int taskId) {
        return owned.task(session.requireUser(), taskId);
    }

    @Override
    public Task editTask(int taskId, String rawTitle, Priority priority, LocalDate deadline) {
        Task task = owned.task(session.requireUser(), taskId);
        if (task.isDone()) {
            throw new OperationNotAllowedException("کار انجام‌شده قابل ویرایش نیست؛ ابتدا آن را به حالت انجام‌نشده برگردانید");
        }
        String title = validTitle(rawTitle);
        checkDeadline(deadline);
        task.edit(title, priority, deadline);
        return task;
    }

    @Override
    public StatusChange changeStatus(int taskId, TaskStatus target) {
        Task task = owned.task(session.requireUser(), taskId);
        if (task.getStatus() == target) {
            throw new OperationNotAllowedException("کار هم‌اکنون در وضعیت «" + target.label() + "» است");
        }
        if (target == TaskStatus.DONE) {
            task.markDone();
        } else {
            task.markNotDone();
        }
        int remaining = (int) tasks.findByList(task.getList()).stream().filter(t -> !t.isDone()).count();
        return new StatusChange(task, remaining);
    }

    @Override
    public void deleteTask(int taskId) {
        Task task = owned.task(session.requireUser(), taskId);
        tasks.remove(task);
    }

    @Override
    public List<Task> overdueTasks() {
        User user = session.requireUser();
        LocalDate today = LocalDate.now(clock);
        List<Task> result = new ArrayList<>();
        for (Task task : tasks.findByOwner(user)) {
            if (task.isOverdue(today)) {
                result.add(task);
            }
        }
        result.sort(Comparator.comparing(Task::getDeadline).thenComparingInt(Task::getId));
        return result;
    }

    private static String validTitle(String rawTitle) {
        String title = rawTitle == null ? "" : rawTitle.trim();
        if (title.isEmpty()) {
            throw new ValidationException("عنوان کار الزامی است");
        }
        if (title.length() > MAX_TITLE_LENGTH) {
            throw new ValidationException("عنوان کار نباید بیش از ۸۰ نویسه باشد");
        }
        return title;
    }

    private void checkDeadline(LocalDate deadline) {
        if (deadline != null && deadline.isBefore(LocalDate.now(clock))) {
            throw new ValidationException("مهلت نمی‌تواند پیش از امروز باشد");
        }
    }
}
