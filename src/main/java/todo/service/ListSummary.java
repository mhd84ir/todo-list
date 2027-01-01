package todo.service;

import todo.model.TaskList;

/** A list together with the number of its tasks that are not done yet (story 5). */
public record ListSummary(TaskList list, int notDoneCount) {
}
