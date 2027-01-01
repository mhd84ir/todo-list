package todo.repository.memory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import todo.model.User;
import todo.repository.UserRepository;

/** Keeps the users in a map for as long as the program runs. */
public class InMemoryUserRepository implements UserRepository {

    private final Map<String, User> users = new LinkedHashMap<>();

    @Override
    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(users.get(username));
    }

    @Override
    public void add(User user) {
        users.put(user.getUsername(), user);
    }
}
