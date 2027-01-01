package todo.service;

/** The operation is not allowed in the current state: deleting a list that has tasks, editing a done task, and so on. */
public class OperationNotAllowedException extends ServiceException {

    public OperationNotAllowedException(String message) {
        super(message);
    }
}
