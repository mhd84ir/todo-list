package todo.repository;

import java.util.List;
import java.util.Optional;
import todo.model.TaskList;
import todo.model.User;

/**
 * Storage of task lists. Every implementation must keep this contract; the tests in
 * {@code TaskListRepositoryContract} check it for each implementation.
 *
 * <p>Lists returned by the find methods are in increasing id order, are never null and are copies: changing a
 * returned collection does not change the storage.
 */
public interface TaskListRepository {

    /**
     * Gives the id for a list that is about to be stored.
     *
     * <p>Postcondition: the id is positive, is not the id of any stored list and is larger than every id returned
     * by an earlier call (the first call returns 1).
     *
     * @throws DataAccessException when the storage could not be used
     */
    int nextId();

    /**
     * @return the list with this id, or {@link Optional#empty()} when there is none (a normal answer, not an error)
     * @throws DataAccessException when the storage could not be read; never for an empty result
     */
    Optional<TaskList> findById(int id);

    /**
     * @return all lists of this owner, or an empty list when the owner has none (a normal answer, not an error)
     * @throws DataAccessException when the storage could not be read; never for an empty result
     */
    List<TaskList> findByOwner(User owner);

    /**
     * @return the list of this owner whose name is exactly {@code name}, or {@link Optional#empty()} when there is
     *         none (a normal answer, not an error)
     * @throws DataAccessException when the storage could not be read; never for an empty result
     */
    Optional<TaskList> findByOwnerAndName(User owner, String name);

    /**
     * Stores a new list. Precondition: no stored list has this id. Postcondition: {@code findById} returns it.
     *
     * @throws DataAccessException when the storage could not be written; nothing has been stored then
     */
    void add(TaskList list);

    /**
     * Removes a list. Postcondition: no find method returns it any more. Removing a list that is not stored has
     * no effect and is not an error.
     *
     * @throws DataAccessException when the storage could not be written; nothing has been removed then
     */
    void remove(TaskList list);
}
