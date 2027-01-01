package todo.model;

import java.time.LocalDate;
import java.util.Objects;

/** One thing to do. It belongs to one list, has an optional deadline and is either done or not done. */
public final class Task {

    private final int id;
    private final TaskList list;
    private String title;
    private Priority priority;
    private LocalDate deadline;
    private TaskStatus status = TaskStatus.NOT_DONE;

    /** Creates a not-done task. The title is expected to be trimmed and valid already; the deadline may be null. */
    public Task(int id, TaskList list, String title, Priority priority, LocalDate deadline) {
        this.id = id;
        this.list = Objects.requireNonNull(list);
        this.title = Objects.requireNonNull(title);
        this.priority = Objects.requireNonNull(priority);
        this.deadline = deadline;
    }

    public int getId() {
        return id;
    }

    public TaskList getList() {
        return list;
    }

    public String getTitle() {
        return title;
    }

    public Priority getPriority() {
        return priority;
    }

    /** The deadline, or null when the task has none. */
    public LocalDate getDeadline() {
        return deadline;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public boolean isDone() {
        return status == TaskStatus.DONE;
    }

    /** A task is overdue when it is not done and its deadline lies before today. */
    public boolean isOverdue(LocalDate today) {
        return !isDone() && deadline != null && deadline.isBefore(today);
    }

    public boolean isOwnedBy(User user) {
        return list.isOwnedBy(user);
    }

    /** Replaces title, priority and deadline (null removes the deadline). The caller has validated the values. */
    public void edit(String title, Priority priority, LocalDate deadline) {
        this.title = Objects.requireNonNull(title);
        this.priority = Objects.requireNonNull(priority);
        this.deadline = deadline;
    }

    public void markDone() {
        status = TaskStatus.DONE;
    }

    public void markNotDone() {
        status = TaskStatus.NOT_DONE;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Task that && id == that.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "Task[" + id + ", " + title + "]";
    }
}
