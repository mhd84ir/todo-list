package todo.repository;

import java.util.Optional;
import todo.model.User;

/**
 * Storage of registered users. Every implementation must keep this contract; the tests in
 * {@code UserRepositoryContract} check it for each implementation.
 */
public interface UserRepository {

    /**
     * Finds the user whose username is exactly {@code username} (no trimming, no case folding).
     *
     * @return the user, or {@link Optional#empty()} when nobody has this username. An unknown username is a normal
     *         answer and is never reported as an exception.
     * @throws DataAccessException when the storage could not be read. It is thrown only for that, never for an
     *         empty result.
     */
    Optional<User> findByUsername(String username);

    /**
     * Stores a new user.
     *
     * <p>Precondition: no stored user has the same username (the caller asked {@link #findByUsername} first).
     * Postcondition: {@code findByUsername(user.getUsername())} returns this user.
     *
     * @throws DataAccessException when the storage could not be written; nothing has been stored then
     */
    void add(User user);
}
