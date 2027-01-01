package todo.model;

import java.util.Objects;

/** A registered person. The username is the identity. */
public final class User {

    private final String username;
    private final PasswordHash passwordHash;

    public User(String username, PasswordHash passwordHash) {
        this.username = Objects.requireNonNull(username);
        this.passwordHash = Objects.requireNonNull(passwordHash);
    }

    public String getUsername() {
        return username;
    }

    public boolean passwordMatches(String rawPassword) {
        return passwordHash.matches(rawPassword);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof User that && username.equals(that.username);
    }

    @Override
    public int hashCode() {
        return username.hashCode();
    }

    @Override
    public String toString() {
        return "User[" + username + "]";
    }
}
