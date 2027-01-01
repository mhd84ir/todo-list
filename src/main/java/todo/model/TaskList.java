package todo.model;

import java.util.Objects;

/** A named list of tasks that belongs to one user. The id is the identity. */
public final class TaskList {

    private final int id;
    private final String name;
    private final User owner;

    public TaskList(int id, String name, User owner) {
        this.id = id;
        this.name = Objects.requireNonNull(name);
        this.owner = Objects.requireNonNull(owner);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public User getOwner() {
        return owner;
    }

    public boolean isOwnedBy(User user) {
        return owner.equals(user);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof TaskList that && id == that.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "TaskList[" + id + ", " + name + "]";
    }
}
