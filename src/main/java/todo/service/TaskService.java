package todo.service;

import java.time.LocalDate;
import java.util.List;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskStatus;

/** Stories 7 to 12: the tasks of the logged-in user. All methods need a login and never touch foreign tasks. */
public interface TaskService {

    /**
     * Story 7. The title is trimmed and 1 to 80 characters; the deadline is optional (null) and must not be
     * before today. The new task is not done.
     *
     * @throws NotLoggedInException for a guest
     * @throws NotFoundException when the list does not exist or belongs to someone else
     * @throws ValidationException when the title or the deadline is invalid
     */
    Task addTask(int listId, String title, Priority priority, LocalDate deadline);

    /**
     * Story 8. The tasks of one list in creation order; empty when the list has none.
     *
     * @throws NotLoggedInException for a guest
     * @throws NotFoundException when the list does not exist or belongs to someone else
     */
    List<Task> tasksOf(int listId);

    /**
     * Looks up one task, for instance to show its title before a deletion is confirmed.
     *
     * @throws NotLoggedInException for a guest
     * @throws NotFoundException when the task does not exist or belongs to someone else
     */
    Task findTask(int taskId);

    /**
     * Story 9. Replaces title, priority and deadline (null removes the deadline) of a not-done task, following the
     * rules of story 7. When any value is invalid nothing is changed.
     *
     * @throws NotLoggedInException for a guest
     * @throws NotFoundException when the task does not exist or belongs to someone else
     * @throws OperationNotAllowedException when the task is done
     * @throws ValidationException when the title or the deadline is invalid
     */
    Task editTask(int taskId, String title, Priority priority, LocalDate deadline);

    /**
     * Story 10. Sets the status and reports how many tasks of the list are still not done.
     *
     * @throws NotLoggedInException for a guest
     * @throws NotFoundException when the task does not exist or belongs to someone else
     * @throws OperationNotAllowedException when the task already has the requested status
     */
    StatusChange changeStatus(int taskId, TaskStatus target);

    /**
     * Story 11. Deletes the task in either status; asking the user to confirm is the caller's job.
     *
     * @throws NotLoggedInException for a guest
     * @throws NotFoundException when the task does not exist or belongs to someone else
     */
    void deleteTask(int taskId);

    /**
     * Story 12. Not-done tasks of all the user's lists whose deadline is before today, ordered by deadline and then
     * by id; empty when there are none.
     *
     * @throws NotLoggedInException for a guest
     */
    List<Task> overdueTasks();
}
