package todo.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.util.List;
import org.junit.jupiter.api.Test;
import todo.model.Task;
import todo.model.TaskList;
import todo.repository.DataAccessException;
import todo.repository.memory.InMemoryTaskRepository;
import todo.service.NotFoundException;
import todo.service.StorageUnavailableException;
import todo.service.TaskService;

/** A repository failure is not swallowed by the service; the wrapper turns it into a service exception. */
class StorageFailureTranslatorTest {

    private final ServiceFixture f = new ServiceFixture();

    private TaskService taskServiceOverBrokenTaskStorage() {
        InMemoryTaskRepository broken = new InMemoryTaskRepository() {
            @Override
            public List<Task> findByList(TaskList list) {
                throw new DataAccessException("cannot read");
            }
        };
        return new DefaultTaskService(f.session, f.lists, broken, Clock.systemUTC());
    }

    @Test
    void theServiceLetsTheDataAccessExceptionThrough() {
        f.loginAs("ali");
        int listId = f.listService.createList("خرید").getId();
        assertThrows(DataAccessException.class, () -> taskServiceOverBrokenTaskStorage().tasksOf(listId));
    }

    @Test
    void theWrapperTurnsItIntoAStorageUnavailableException() {
        f.loginAs("ali");
        int listId = f.listService.createList("خرید").getId();
        TaskService wrapped = StorageFailureTranslator.wrap(TaskService.class, taskServiceOverBrokenTaskStorage());
        StorageUnavailableException e = assertThrows(StorageUnavailableException.class, () -> wrapped.tasksOf(listId));
        assertTrue(e.getMessage().contains("خطای دسترسی به داده‌ها"));
    }

    @Test
    void otherServiceExceptionsPassThroughUnchanged() {
        f.loginAs("ali");
        TaskService wrapped = StorageFailureTranslator.wrap(TaskService.class, f.taskService);
        NotFoundException e = assertThrows(NotFoundException.class, () -> wrapped.tasksOf(99));
        assertEquals("مورد یافت نشد", e.getMessage());
    }
}
