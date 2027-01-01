package todo.service;

/** A value given by the user breaks a rule of the story (empty, too long, too short, deadline in the past). */
public class ValidationException extends ServiceException {

    public ValidationException(String message) {
        super(message);
    }
}
