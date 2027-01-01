package todo.service;

import java.util.Optional;
import todo.model.User;

/** Stories 1 to 3: registration, login and logout. */
public interface AccountService {

    /**
     * Story 1. The username is trimmed and must then be non-empty and unused; the password is required and needs
     * at least 8 characters and is stored only as a hash. Registering does not log in.
     *
     * @throws ValidationException when the username or the password is invalid
     * @throws ConflictException when the username is taken
     */
    User register(String username, String password);

    /**
     * Story 2. Starts a session only when username (trimmed) and password are both right.
     *
     * @throws AuthenticationException otherwise; the user stays a guest
     */
    User login(String username, String password);

    /** Story 3. Ends the session; it has no effect for a guest. */
    void logout();

    /** The logged-in user, or empty for a guest. */
    Optional<User> currentUser();
}
