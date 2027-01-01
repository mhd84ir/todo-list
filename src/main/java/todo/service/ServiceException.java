package todo.service;

/** A rejected operation. The message is the reason shown to the user. */
public class ServiceException extends RuntimeException {

    public ServiceException(String message) {
        super(message);
    }
}
