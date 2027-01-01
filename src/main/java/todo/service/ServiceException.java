package todo.service;

/** A rejected operation. The message is the reason shown to the user; the subclasses say what kind of rejection it is. */
public class ServiceException extends RuntimeException {

    public ServiceException(String message) {
        super(message);
    }
}
