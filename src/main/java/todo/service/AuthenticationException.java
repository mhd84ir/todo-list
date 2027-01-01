package todo.service;

/** Login failed. The message does not say whether the username or the password was wrong. */
public class AuthenticationException extends ServiceException {

    public AuthenticationException() {
        super("نام کاربری یا رمز عبور نادرست است");
    }
}
