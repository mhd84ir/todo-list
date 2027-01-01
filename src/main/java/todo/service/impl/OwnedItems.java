package todo.service.impl;

import todo.model.Task;
import todo.model.TaskList;
import todo.model.User;
import todo.repository.TaskListRepository;
import todo.repository.TaskRepository;
import todo.service.NotFoundException;

/**
 * Finds a list or task by id and only hands it out when it belongs to the given user. This is the one place
 * that turns "missing" and "someone else's" into the same {@link NotFoundException}.
 */
final class OwnedItems {

    private final TaskListRepository lists;
    private final TaskRepository tasks;

    OwnedItems(TaskListRepository lists, TaskRepository tasks) {
        this.lists = lists;
        this.tasks = tasks;
    }

    TaskList list(User user, int listId) {
        return lists.findById(listId).filter(list -> list.isOwnedBy(user)).orElseThrow(NotFoundException::new);
    }

    Task task(User user, int taskId) {
        return tasks.findById(taskId).filter(task -> task.isOwnedBy(user)).orElseThrow(NotFoundException::new);
    }
}
