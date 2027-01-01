package todo.service;

/** The value is valid but already taken: a username or a list name that exists. */
public class ConflictException extends ServiceException {

    public ConflictException(String message) {
        super(message);
    }
}
