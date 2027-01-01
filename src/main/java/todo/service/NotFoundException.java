package todo.service;

/** The list or task that was asked for does not exist or belongs to another user; both look the same to the caller. */
public class NotFoundException extends ServiceException {

    public NotFoundException() {
        super("مورد یافت نشد");
    }
}
