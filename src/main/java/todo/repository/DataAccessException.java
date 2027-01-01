package todo.repository;

/**
 * The storage could not be read or written. It is thrown by repository methods only for a failure of the storage
 * itself; "nothing found" is never reported this way (see the contracts of the find methods).
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
