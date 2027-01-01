package todo.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskList;
import todo.model.TaskStatus;
import todo.model.User;

/**
 * Everything about lists and tasks (stories 4 to 12). Lists and tasks are kept in two in-memory maps.
 * Every method receives the user who acts and only sees that user's own lists and tasks.
 */
public class TodoService {

    private static final int MAX_LIST_NAME = 40;
    private static final int MAX_TITLE = 80;
    private static final String NOT_FOUND = "مورد یافت نشد";

    private final Clock clock;
    private final Map<Integer, TaskList> lists = new LinkedHashMap<>();
    private final Map<Integer, Task> tasks = new LinkedHashMap<>();
    private int nextListId = 1;
    private int nextTaskId = 1;

    public TodoService(Clock clock) {
        this.clock = clock;
    }

    // ---------------------------------------------------------------- lists

    /** Story 4: the name is trimmed, 1 to 40 characters and unique among the user's lists. */
    public TaskList createList(User user, String rawName) {
        String name = rawName == null ? "" : rawName.trim();
        if (name.isEmpty()) {
            throw new ServiceException("نام فهرست الزامی است");
        }
        if (name.length() > MAX_LIST_NAME) {
            throw new ServiceException("نام فهرست نباید بیش از ۴۰ نویسه باشد");
        }
        for (TaskList existing : lists.values()) {
            if (existing.isOwnedBy(user) && existing.getName().equals(name)) {
                throw new ServiceException("فهرستی با این نام قبلاً ساخته‌اید");
            }
        }
        TaskList list = new TaskList(nextListId++, name, user);
        lists.put(list.getId(), list);
        return list;
    }

    /** Story 5: the user's lists in creation order, each with its number of not-done tasks. */
    public List<ListSummary> viewLists(User user) {
        List<ListSummary> result = new ArrayList<>();
        for (TaskList list : lists.values()) {
            if (list.isOwnedBy(user)) {
                result.add(new ListSummary(list, countNotDone(list)));
            }
        }
        return result;
    }

    /** Story 6: only an empty list can be deleted; a single task, even a done one, blocks it. */
    public void deleteList(User user, int listId) {
        TaskList list = ownedList(user, listId);
        for (Task task : tasks.values()) {
            if (task.getList().equals(list)) {
                throw new ServiceException("فهرست خالی نیست؛ ابتدا همه‌ی کارهای آن (حتی کارهای انجام‌شده) را حذف کنید");
            }
        }
        lists.remove(list.getId());
    }

    // ---------------------------------------------------------------- tasks

    /** Story 7: title 1 to 80 characters after trimming, deadline (optional) not before today. */
    public Task addTask(User user, int listId, String rawTitle, Priority priority, LocalDate deadline) {
        TaskList list = ownedList(user, listId);
        String title = validTitle(rawTitle);
        checkDeadline(deadline);
        Task task = new Task(nextTaskId++, list, title, priority, deadline);
        tasks.put(task.getId(), task);
        return task;
    }

    /** Story 8: the tasks of one list in creation order. */
    public List<Task> tasksOf(User user, int listId) {
        TaskList list = ownedList(user, listId);
        List<Task> result = new ArrayList<>();
        for (Task task : tasks.values()) {
            if (task.getList().equals(list)) {
                result.add(task);
            }
        }
        return result;
    }

    /** Looks up one of the user's tasks; used before asking for a deletion to be confirmed. */
    public Task findTask(User user, int taskId) {
        return ownedTask(user, taskId);
    }

    /** Story 9: only a not-done task can be edited; when any value is invalid nothing changes. */
    public Task editTask(User user, int taskId, String rawTitle, Priority priority, LocalDate deadline) {
        Task task = ownedTask(user, taskId);
        if (task.isDone()) {
            throw new ServiceException("کار انجام‌شده قابل ویرایش نیست؛ ابتدا آن را به حالت انجام‌نشده برگردانید");
        }
        String title = validTitle(rawTitle);
        checkDeadline(deadline);
        task.edit(title, priority, deadline);
        return task;
    }

    /** Story 10: marks the task done or not done; asking for the status it already has is rejected. */
    public StatusChange changeStatus(User user, int taskId, TaskStatus target) {
        Task task = ownedTask(user, taskId);
        if (task.getStatus() == target) {
            throw new ServiceException("کار هم‌اکنون در وضعیت «" + target.label() + "» است");
        }
        if (target == TaskStatus.DONE) {
            task.markDone();
        } else {
            task.markNotDone();
        }
        return new StatusChange(task, countNotDone(task.getList()));
    }

    /** Story 11: deletes the task in either status. The confirmation is asked by the caller. */
    public void deleteTask(User user, int taskId) {
        Task task = ownedTask(user, taskId);
        tasks.remove(task.getId());
    }

    /** Story 12: not-done tasks of all the user's lists whose deadline is before today, oldest deadline first. */
    public List<Task> overdueTasks(User user) {
        LocalDate today = LocalDate.now(clock);
        List<Task> result = new ArrayList<>();
        for (Task task : tasks.values()) {
            if (task.isOwnedBy(user) && task.isOverdue(today)) {
                result.add(task);
            }
        }
        result.sort(Comparator.comparing(Task::getDeadline).thenComparingInt(Task::getId));
        return result;
    }

    // ---------------------------------------------------------------- helpers

    private TaskList ownedList(User user, int listId) {
        TaskList list = lists.get(listId);
        if (list == null || !list.isOwnedBy(user)) {
            throw new ServiceException(NOT_FOUND);
        }
        return list;
    }

    private Task ownedTask(User user, int taskId) {
        Task task = tasks.get(taskId);
        if (task == null || !task.isOwnedBy(user)) {
            throw new ServiceException(NOT_FOUND);
        }
        return task;
    }

    private int countNotDone(TaskList list) {
        int count = 0;
        for (Task task : tasks.values()) {
            if (task.getList().equals(list) && !task.isDone()) {
                count++;
            }
        }
        return count;
    }

    private static String validTitle(String rawTitle) {
        String title = rawTitle == null ? "" : rawTitle.trim();
        if (title.isEmpty()) {
            throw new ServiceException("عنوان کار الزامی است");
        }
        if (title.length() > MAX_TITLE) {
            throw new ServiceException("عنوان کار نباید بیش از ۸۰ نویسه باشد");
        }
        return title;
    }

    private void checkDeadline(LocalDate deadline) {
        if (deadline != null && deadline.isBefore(LocalDate.now(clock))) {
            throw new ServiceException("مهلت نمی‌تواند پیش از امروز باشد");
        }
    }
}
