package todo.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import todo.model.PasswordHash;
import todo.model.TaskList;
import todo.model.User;

/** The contract of {@link TaskListRepository}. Every implementation has a test class that extends this one. */
public abstract class TaskListRepositoryContract {

    protected abstract TaskListRepository createEmpty();

    private TaskListRepository repository;
    private final User ali = new User("ali", PasswordHash.of("secret12"));
    private final User sara = new User("sara", PasswordHash.of("secret12"));

    @BeforeEach
    void setUp() {
        repository = createEmpty();
    }

    private TaskList store(User owner, String name) {
        TaskList list = new TaskList(repository.nextId(), name, owner);
        repository.add(list);
        return list;
    }

    @Test
    void idsStartAtOneAndOnlyGrow() {
        int first = repository.nextId();
        int second = repository.nextId();
        assertEquals(1, first);
        assertTrue(second > first);
    }

    @Test
    void idsAreNotReusedAfterRemoval() {
        TaskList list = store(ali, "a");
        repository.remove(list);
        assertNotEquals(list.getId(), repository.nextId());
    }

    @Test
    void unknownIdGivesEmptyAndNoException() {
        assertTrue(repository.findById(42).isEmpty());
    }

    @Test
    void addedListCanBeFoundById() {
        TaskList list = store(ali, "خرید");
        assertEquals(Optional.of(list), repository.findById(list.getId()));
    }

    @Test
    void ownerWithoutListsGetsAnEmptyListAndNoException() {
        store(ali, "خرید");
        assertEquals(List.of(), repository.findByOwner(sara));
    }

    @Test
    void findByOwnerReturnsOnlyThatOwnersListsInIdOrder() {
        TaskList a1 = store(ali, "الف");
        store(sara, "ب");
        TaskList a2 = store(ali, "پ");
        assertEquals(List.of(a1, a2), repository.findByOwner(ali));
    }

    @Test
    void returnedListIsACopy() {
        store(ali, "خرید");
        repository.findByOwner(ali).clear();
        assertEquals(1, repository.findByOwner(ali).size());
    }

    @Test
    void findByOwnerAndNameIsExactAndPerOwner() {
        TaskList list = store(ali, "خرید");
        assertEquals(Optional.of(list), repository.findByOwnerAndName(ali, "خرید"));
        assertTrue(repository.findByOwnerAndName(ali, "خرید ").isEmpty());
        assertTrue(repository.findByOwnerAndName(sara, "خرید").isEmpty());
    }

    @Test
    void removedListIsGoneFromEveryFindMethod() {
        TaskList list = store(ali, "خرید");
        repository.remove(list);
        assertTrue(repository.findById(list.getId()).isEmpty());
        assertTrue(repository.findByOwner(ali).isEmpty());
        assertTrue(repository.findByOwnerAndName(ali, "خرید").isEmpty());
    }

    @Test
    void removingAListThatIsNotStoredChangesNothing() {
        TaskList kept = store(ali, "خرید");
        repository.remove(new TaskList(99, "ناشناس", ali));
        assertFalse(repository.findByOwner(ali).isEmpty());
        assertEquals(Optional.of(kept), repository.findById(kept.getId()));
    }
}
