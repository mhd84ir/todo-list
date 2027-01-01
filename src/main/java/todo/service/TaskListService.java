package todo.service;

import java.util.List;
import todo.model.TaskList;

/** Stories 4 to 6: the lists of the logged-in user. All methods need a login and never touch foreign lists. */
public interface TaskListService {

    /**
     * Story 4. The name is trimmed, 1 to 40 characters and unique among the user's lists.
     *
     * @throws NotLoggedInException for a guest
     * @throws ValidationException when the name is empty or too long
     * @throws ConflictException when the user already has a list with this name
     */
    TaskList createList(String name);

    /**
     * Story 5. The user's lists in creation order, each with its number of not-done tasks; empty when the user
     * has no list.
     *
     * @throws NotLoggedInException for a guest
     */
    List<ListSummary> viewLists();

    /**
     * Story 6. Deletes an empty list.
     *
     * @throws NotLoggedInException for a guest
     * @throws NotFoundException when the list does not exist or belongs to someone else
     * @throws OperationNotAllowedException when the list has any task, even a done one
     */
    void deleteList(int listId);
}
