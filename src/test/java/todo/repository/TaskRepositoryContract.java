package todo.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import todo.model.PasswordHash;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskList;
import todo.model.User;

/** The contract of {@link TaskRepository}. Every implementation has a test class that extends this one. */
public abstract class TaskRepositoryContract {

    protected abstract TaskRepository createEmpty();

    private TaskRepository repository;
    private final User ali = new User("ali", PasswordHash.of("secret12"));
    private final User sara = new User("sara", PasswordHash.of("secret12"));
    private final TaskList aliShopping = new TaskList(1, "خرید", ali);
    private final TaskList aliStudy = new TaskList(2, "درس", ali);
    private final TaskList saraList = new TaskList(3, "کار", sara);

    @BeforeEach
    void setUp() {
        repository = createEmpty();
    }

    private Task store(TaskList list, String title) {
        Task task = new Task(repository.nextId(), list, title, Priority.MEDIUM, null);
        repository.add(task);
        return task;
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
        Task task = store(aliShopping, "شیر");
        repository.remove(task);
        assertNotEquals(task.getId(), repository.nextId());
    }

    @Test
    void unknownIdGivesEmptyAndNoException() {
        assertTrue(repository.findById(42).isEmpty());
    }

    @Test
    void addedTaskCanBeFoundById() {
        Task task = store(aliShopping, "شیر");
        assertEquals(Optional.of(task), repository.findById(task.getId()));
    }

    @Test
    void emptyListGivesAnEmptyResultAndNoException() {
        store(aliShopping, "شیر");
        assertEquals(List.of(), repository.findByList(aliStudy));
    }

    @Test
    void findByListReturnsTheTasksOfThatListInIdOrderInBothStatuses() {
        Task milk = store(aliShopping, "شیر");
        store(aliStudy, "تمرین");
        Task bread = store(aliShopping, "نان");
        bread.markDone();
        assertEquals(List.of(milk, bread), repository.findByList(aliShopping));
    }

    @Test
    void findByOwnerCoversAllListsOfTheOwnerOnly() {
        Task a = store(aliShopping, "شیر");
        store(saraList, "راز");
        Task b = store(aliStudy, "تمرین");
        assertEquals(List.of(a, b), repository.findByOwner(ali));
        assertEquals(1, repository.findByOwner(sara).size());
    }

    @Test
    void ownerWithoutTasksGetsAnEmptyListAndNoException() {
        store(aliShopping, "شیر");
        assertEquals(List.of(), repository.findByOwner(new User("nobody", PasswordHash.of("secret12"))));
    }

    @Test
    void returnedListIsACopy() {
        store(aliShopping, "شیر");
        repository.findByList(aliShopping).clear();
        assertEquals(1, repository.findByList(aliShopping).size());
    }

    @Test
    void removedTaskIsGoneFromEveryFindMethod() {
        Task task = store(aliShopping, "شیر");
        repository.remove(task);
        assertTrue(repository.findById(task.getId()).isEmpty());
        assertTrue(repository.findByList(aliShopping).isEmpty());
        assertTrue(repository.findByOwner(ali).isEmpty());
    }

    @Test
    void removingATaskThatIsNotStoredChangesNothing() {
        Task kept = store(aliShopping, "شیر");
        repository.remove(new Task(99, aliShopping, "ناشناس", Priority.LOW, null));
        assertEquals(List.of(kept), repository.findByList(aliShopping));
    }
}
