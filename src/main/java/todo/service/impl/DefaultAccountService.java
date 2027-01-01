package todo.service.impl;

import java.util.Optional;
import todo.model.PasswordHash;
import todo.model.User;
import todo.repository.UserRepository;
import todo.service.AccountService;
import todo.service.AuthenticationException;
import todo.service.ConflictException;
import todo.service.Session;
import todo.service.ValidationException;

/** Registration, login and logout on top of a {@link UserRepository} and the {@link Session}. */
public class DefaultAccountService implements AccountService {

    private static final int MIN_PASSWORD_LENGTH = 8;

    private final Session session;
    private final UserRepository users;

    public DefaultAccountService(Session session, UserRepository users) {
        this.session = session;
        this.users = users;
    }

    @Override
    public User register(String rawUsername, String rawPassword) {
        String username = rawUsername == null ? "" : rawUsername.trim();
        String password = rawPassword == null ? "" : rawPassword;
        if (username.isEmpty()) {
            throw new ValidationException("نام کاربری الزامی است");
        }
        if (password.isEmpty()) {
            throw new ValidationException("رمز عبور الزامی است");
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("رمز عبور باید دست‌کم ۸ نویسه باشد");
        }
        if (users.findByUsername(username).isPresent()) {
            throw new ConflictException("این نام کاربری قبلاً ثبت شده است");
        }
        User user = new User(username, PasswordHash.of(password));
        users.add(user);
        return user;
    }

    @Override
    public User login(String rawUsername, String rawPassword) {
        String username = rawUsername == null ? "" : rawUsername.trim();
        String password = rawPassword == null ? "" : rawPassword;
        User user = users.findByUsername(username).filter(found -> found.passwordMatches(password))
                .orElseThrow(AuthenticationException::new);
        session.start(user);
        return user;
    }

    @Override
    public void logout() {
        session.end();
    }

    @Override
    public Optional<User> currentUser() {
        return session.user();
    }
}
