package todo.service;

/** A list or task operation was called while nobody is logged in (stories 4 to 12 need a login). */
public class NotLoggedInException extends ServiceException {

    public NotLoggedInException() {
        super("برای این کار باید وارد حساب خود شوید");
    }
}
