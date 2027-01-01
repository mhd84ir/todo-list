package todo.service;

import todo.model.Task;

/** Result of a status change: the task and how many tasks of its list are still not done (story 10). */
public record StatusChange(Task task, int remainingInList) {
}
