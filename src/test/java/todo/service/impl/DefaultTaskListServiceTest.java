package todo.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import todo.model.Priority;
import todo.model.TaskList;
import todo.model.TaskStatus;
import todo.service.ConflictException;
import todo.service.ListSummary;
import todo.service.NotFoundException;
import todo.service.NotLoggedInException;
import todo.service.OperationNotAllowedException;
import todo.service.ValidationException;

/** Stories 4 to 6, and the login requirement of story 3. */
class DefaultTaskListServiceTest {

    private final ServiceFixture f = new ServiceFixture();

    @BeforeEach
    void logIn() {
        f.loginAs("ali");
    }

    @Test
    void everyOperationNeedsALoginAgainAfterLogout() {
        f.listService.createList("خرید");
        f.accounts.logout();
        assertThrows(NotLoggedInException.class, () -> f.listService.createList("دیگر"));
        assertThrows(NotLoggedInException.class, () -> f.listService.viewLists());
        assertThrows(NotLoggedInException.class, () -> f.listService.deleteList(1));
    }

    @Test
    void theNameIsTrimmedAndTheListGetsAnId() {
        TaskList list = f.listService.createList("  خرید  ");
        assertEquals("خرید", list.getName());
        assertEquals(1, list.getId());
        assertEquals(2, f.listService.createList("درس").getId());
    }

    @Test
    void theNameMustHaveOneToFortyCharacters() {
        assertThrows(ValidationException.class, () -> f.listService.createList("   "));
        assertThrows(ValidationException.class, () -> f.listService.createList("ا".repeat(41)));
        f.listService.createList("ا".repeat(40));
        assertEquals(1, f.listService.viewLists().size(), "rejected names create nothing");
    }

    @Test
    void theNameIsUniquePerUserAfterTrimming() {
        f.listService.createList("خرید");
        assertThrows(ConflictException.class, () -> f.listService.createList(" خرید "));
        f.accounts.logout();
        f.loginAs("sara");
        f.listService.createList("خرید");
    }

    @Test
    void viewListsCountsOnlyTasksThatAreNotDone() {
        TaskList shopping = f.listService.createList("خرید");
        f.listService.createList("خالی");
        f.taskService.addTask(shopping.getId(), "شیر", Priority.LOW, null);
        int bread = f.taskService.addTask(shopping.getId(), "نان", Priority.LOW, null).getId();
        f.taskService.changeStatus(bread, TaskStatus.DONE);
        List<ListSummary> summaries = f.listService.viewLists();
        assertEquals(2, summaries.size());
        assertEquals(1, summaries.get(0).notDoneCount());
        assertEquals(0, summaries.get(1).notDoneCount());
    }

    @Test
    void aUserWithoutListsGetsAnEmptyList() {
        assertTrue(f.listService.viewLists().isEmpty());
    }

    @Test
    void anEmptyListCanBeDeleted() {
        TaskList list = f.listService.createList("خرید");
        f.listService.deleteList(list.getId());
        assertTrue(f.listService.viewLists().isEmpty());
    }

    @Test
    void aListWithATaskCannotBeDeletedEvenWhenTheTaskIsDone() {
        TaskList list = f.listService.createList("خرید");
        int task = f.taskService.addTask(list.getId(), "شیر", Priority.LOW, null).getId();
        assertThrows(OperationNotAllowedException.class, () -> f.listService.deleteList(list.getId()));
        f.taskService.changeStatus(task, TaskStatus.DONE);
        assertThrows(OperationNotAllowedException.class, () -> f.listService.deleteList(list.getId()));
        assertEquals(1, f.listService.viewLists().size(), "a rejected deletion changes nothing");
    }

    @Test
    void missingAndForeignListsLookTheSame() {
        TaskList mine = f.listService.createList("خرید");
        assertThrows(NotFoundException.class, () -> f.listService.deleteList(99));
        f.accounts.logout();
        f.loginAs("sara");
        NotFoundException foreign = assertThrows(NotFoundException.class, () -> f.listService.deleteList(mine.getId()));
        assertEquals("مورد یافت نشد", foreign.getMessage());
        f.accounts.logout();
        f.loginAs("ali");
        assertEquals(1, f.listService.viewLists().size());
    }
}
