package todo.service;

/**
 * The data could not be read or written (a repository reported a data-access error). It tells the caller that
 * the operation did not happen, which is different from "nothing found" or "not allowed".
 */
public class StorageUnavailableException extends ServiceException {

    public StorageUnavailableException() {
        super("خطای دسترسی به داده‌ها؛ عملیات انجام نشد");
    }
}
