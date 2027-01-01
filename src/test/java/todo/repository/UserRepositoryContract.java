package todo.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import todo.model.PasswordHash;
import todo.model.User;

/** The contract of {@link UserRepository}. Every implementation has a test class that extends this one. */
public abstract class UserRepositoryContract {

    protected abstract UserRepository createEmpty();

    private UserRepository repository;

    @BeforeEach
    void setUp() {
        repository = createEmpty();
    }

    private static User user(String name) {
        return new User(name, PasswordHash.of("secret12"));
    }

    @Test
    void unknownUsernameGivesEmptyAndNoException() {
        assertTrue(repository.findByUsername("nobody").isEmpty());
    }

    @Test
    void addedUserCanBeFound() {
        User ali = user("ali");
        repository.add(ali);
        assertEquals(Optional.of(ali), repository.findByUsername("ali"));
    }

    @Test
    void lookupIsExactWithoutTrimmingOrCaseFolding() {
        repository.add(user("ali"));
        assertTrue(repository.findByUsername("Ali").isEmpty());
        assertTrue(repository.findByUsername(" ali").isEmpty());
    }

    @Test
    void otherUsersAreNotAffected() {
        User ali = user("ali");
        User sara = user("sara");
        repository.add(ali);
        repository.add(sara);
        assertEquals(Optional.of(ali), repository.findByUsername("ali"));
        assertEquals(Optional.of(sara), repository.findByUsername("sara"));
    }
}
