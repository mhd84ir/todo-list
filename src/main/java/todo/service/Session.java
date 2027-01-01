package todo.service;

import java.util.Optional;
import todo.model.User;

/**
 * Who is logged in right now. Login starts the session, logout ends it, and the list and task services ask it
 * for the acting user, so every operation of stories 4 to 12 needs a login again after a logout.
 */
public class Session {

    private User user;

    public void start(User user) {
        this.user = user;
    }

    public void end() {
        this.user = null;
    }

    public Optional<User> user() {
        return Optional.ofNullable(user);
    }

    /** @throws NotLoggedInException when nobody is logged in */
    public User requireUser() {
        if (user == null) {
            throw new NotLoggedInException();
        }
        return user;
    }
}
