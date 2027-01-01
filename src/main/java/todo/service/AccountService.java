package todo.service;

import java.util.LinkedHashMap;
import java.util.Map;
import todo.model.PasswordHash;
import todo.model.User;

/** Registration and login. Users are kept in memory. */
public class AccountService {

    private static final int MIN_PASSWORD_LENGTH = 8;

    private final Map<String, User> users = new LinkedHashMap<>();

    /** Registers a new user. The username is trimmed and must be unique; the password needs 8 characters. */
    public User register(String rawUsername, String rawPassword) {
        String username = rawUsername == null ? "" : rawUsername.trim();
        String password = rawPassword == null ? "" : rawPassword;
        if (username.isEmpty()) {
            throw new ServiceException("نام کاربری الزامی است");
        }
        if (password.isEmpty()) {
            throw new ServiceException("رمز عبور الزامی است");
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new ServiceException("رمز عبور باید دست‌کم ۸ نویسه باشد");
        }
        if (users.containsKey(username)) {
            throw new ServiceException("این نام کاربری قبلاً ثبت شده است");
        }
        User user = new User(username, PasswordHash.of(password));
        users.put(username, user);
        return user;
    }

    /** Returns the user when username and password are both right, otherwise rejects without saying which was wrong. */
    public User login(String rawUsername, String rawPassword) {
        String username = rawUsername == null ? "" : rawUsername.trim();
        String password = rawPassword == null ? "" : rawPassword;
        User user = users.get(username);
        if (user == null || !user.passwordMatches(password)) {
            throw new ServiceException("نام کاربری یا رمز عبور نادرست است");
        }
        return user;
    }
}
