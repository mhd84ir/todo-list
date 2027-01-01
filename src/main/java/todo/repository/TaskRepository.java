package todo.repository;

import java.util.List;
import java.util.Optional;
import todo.model.Task;
import todo.model.TaskList;
import todo.model.User;

/**
 * Storage of tasks. Every implementation must keep this contract; the tests in {@code TaskRepositoryContract}
 * check it for each implementation.
 *
 * <p>Lists returned by the find methods are in increasing id order, are never null and are copies: changing a
 * returned collection does not change the storage. The task objects themselves are shared with the storage, so
 * a change made through a task (for example marking it done) is a change of the stored data.
 */
public interface TaskRepository {

    /**
     * Gives the id for a task that is about to be stored.
     *
     * <p>Postcondition: the id is positive, is not the id of any stored task and is larger than every id returned
     * by an earlier call (the first call returns 1).
     *
     * @throws DataAccessException when the storage could not be used
     */
    int nextId();

    /**
     * @return the task with this id, or {@link Optional#empty()} when there is none (a normal answer, not an error)
     * @throws DataAccessException when the storage could not be read; never for an empty result
     */
    Optional<Task> findById(int id);

    /**
     * @return the tasks of this list (in either status), or an empty list when the list has none (a normal answer,
     *         not an error)
     * @throws DataAccessException when the storage could not be read; never for an empty result
     */
    List<Task> findByList(TaskList list);

    /**
     * @return the tasks of all lists of this owner, or an empty list when there are none (a normal answer, not an
     *         error)
     * @throws DataAccessException when the storage could not be read; never for an empty result
     */
    List<Task> findByOwner(User owner);

    /**
     * Stores a new task. Precondition: no stored task has this id. Postcondition: {@code findById} returns it.
     *
     * @throws DataAccessException when the storage could not be written; nothing has been stored then
     */
    void add(Task task);

    /**
     * Removes a task. Postcondition: no find method returns it any more. Removing a task that is not stored has
     * no effect and is not an error.
     *
     * @throws DataAccessException when the storage could not be written; nothing has been removed then
     */
    void remove(Task task);
}
