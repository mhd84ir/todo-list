package todo.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskStatus;
import todo.service.NotFoundException;
import todo.service.NotLoggedInException;
import todo.service.OperationNotAllowedException;
import todo.service.StatusChange;
import todo.service.ValidationException;

/** Stories 7 to 12. */
class DefaultTaskServiceTest {

    private static final LocalDate TODAY = ServiceFixture.TODAY;

    private final ServiceFixture f = new ServiceFixture();
    private int listId;

    @BeforeEach
    void logInAndCreateAList() {
        f.loginAs("ali");
        listId = f.listService.createList("خرید").getId();
    }

    private Task add(String title, LocalDate deadline) {
        return f.taskService.addTask(listId, title, Priority.MEDIUM, deadline);
    }

    @Test
    void everyOperationNeedsALogin() {
        add("شیر", null);
        f.accounts.logout();
        assertThrows(NotLoggedInException.class, () -> f.taskService.addTask(listId, "x", Priority.LOW, null));
        assertThrows(NotLoggedInException.class, () -> f.taskService.tasksOf(listId));
        assertThrows(NotLoggedInException.class, () -> f.taskService.findTask(1));
        assertThrows(NotLoggedInException.class, () -> f.taskService.editTask(1, "x", Priority.LOW, null));
        assertThrows(NotLoggedInException.class, () -> f.taskService.changeStatus(1, TaskStatus.DONE));
        assertThrows(NotLoggedInException.class, () -> f.taskService.deleteTask(1));
        assertThrows(NotLoggedInException.class, () -> f.taskService.overdueTasks());
    }

    @Test
    void aNewTaskIsNotDoneHasATrimmedTitleAndAnId() {
        Task task = add("  شیر  ", null);
        assertEquals("شیر", task.getTitle());
        assertEquals(TaskStatus.NOT_DONE, task.getStatus());
        assertNull(task.getDeadline());
        assertEquals(task.getId() + 1, add("شیر", null).getId(), "equal titles are allowed");
    }

    @Test
    void theTitleMustHaveOneToEightyCharacters() {
        assertThrows(ValidationException.class, () -> add("  ", null));
        assertThrows(ValidationException.class, () -> add("ا".repeat(81), null));
        add("ا".repeat(80), null);
        assertEquals(1, f.taskService.tasksOf(listId).size());
    }

    @Test
    void theDeadlineMayBeTodayButNotEarlier() {
        add("امروز", TODAY);
        add("فردا", TODAY.plusDays(1));
        assertThrows(ValidationException.class, () -> add("دیروز", TODAY.minusDays(1)));
        assertEquals(2, f.taskService.tasksOf(listId).size());
    }

    @Test
    void aTaskCannotBeAddedToAMissingOrForeignList() {
        assertThrows(NotFoundException.class, () -> f.taskService.addTask(99, "x", Priority.LOW, null));
        f.accounts.logout();
        f.loginAs("sara");
        assertThrows(NotFoundException.class, () -> f.taskService.addTask(listId, "x", Priority.LOW, null));
        assertThrows(NotFoundException.class, () -> f.taskService.tasksOf(listId));
    }

    @Test
    void tasksOfAListComeInCreationOrderAndAnEmptyListGivesAnEmptyResult() {
        assertTrue(f.taskService.tasksOf(listId).isEmpty());
        Task first = add("الف", null);
        Task second = add("ب", null);
        assertEquals(List.of(first, second), f.taskService.tasksOf(listId));
    }

    @Test
    void editReplacesAllThreeValuesAndCanRemoveTheDeadline() {
        Task task = add("شیر", TODAY.plusDays(5));
        f.taskService.editTask(task.getId(), " شیر کم‌چرب ", Priority.HIGH, TODAY.plusDays(1));
        assertEquals("شیر کم‌چرب", task.getTitle());
        assertEquals(Priority.HIGH, task.getPriority());
        assertEquals(TODAY.plusDays(1), task.getDeadline());
        f.taskService.editTask(task.getId(), "شیر کم‌چرب", Priority.HIGH, null);
        assertNull(task.getDeadline());
    }

    @Test
    void aDoneTaskCannotBeEdited() {
        Task task = add("شیر", null);
        f.taskService.changeStatus(task.getId(), TaskStatus.DONE);
        assertThrows(OperationNotAllowedException.class,
                () -> f.taskService.editTask(task.getId(), "نان", Priority.LOW, null));
        assertEquals("شیر", task.getTitle());
    }

    @Test
    void whenAnyNewValueIsInvalidNothingIsSaved() {
        Task task = add("شیر", TODAY.plusDays(5));
        assertThrows(ValidationException.class,
                () -> f.taskService.editTask(task.getId(), "", Priority.HIGH, TODAY.plusDays(1)));
        assertThrows(ValidationException.class,
                () -> f.taskService.editTask(task.getId(), "نان", Priority.HIGH, TODAY.minusDays(1)));
        assertEquals("شیر", task.getTitle());
        assertEquals(Priority.MEDIUM, task.getPriority());
        assertEquals(TODAY.plusDays(5), task.getDeadline());
    }

    @Test
    void changingTheStatusReportsTheRemainingTasksOfTheList() {
        Task a = add("الف", null);
        Task b = add("ب", null);
        StatusChange afterFirst = f.taskService.changeStatus(a.getId(), TaskStatus.DONE);
        assertEquals(1, afterFirst.remainingInList());
        assertEquals(0, f.taskService.changeStatus(b.getId(), TaskStatus.DONE).remainingInList());
        assertEquals(1, f.taskService.changeStatus(a.getId(), TaskStatus.NOT_DONE).remainingInList());
        assertFalse(a.isDone());
    }

    @Test
    void askingForTheCurrentStatusIsRejected() {
        Task task = add("شیر", null);
        assertThrows(OperationNotAllowedException.class, () -> f.taskService.changeStatus(task.getId(), TaskStatus.NOT_DONE));
        f.taskService.changeStatus(task.getId(), TaskStatus.DONE);
        assertThrows(OperationNotAllowedException.class, () -> f.taskService.changeStatus(task.getId(), TaskStatus.DONE));
    }

    @Test
    void aTaskCanBeDeletedInEitherStatus() {
        Task open = add("الف", null);
        Task done = add("ب", null);
        f.taskService.changeStatus(done.getId(), TaskStatus.DONE);
        f.taskService.deleteTask(open.getId());
        f.taskService.deleteTask(done.getId());
        assertTrue(f.taskService.tasksOf(listId).isEmpty());
        assertThrows(NotFoundException.class, () -> f.taskService.deleteTask(open.getId()));
    }

    @Test
    void foreignTasksAreNotFoundInAnyOperation() {
        Task mine = add("راز", null);
        f.accounts.logout();
        f.loginAs("sara");
        int id = mine.getId();
        assertThrows(NotFoundException.class, () -> f.taskService.findTask(id));
        assertThrows(NotFoundException.class, () -> f.taskService.editTask(id, "x", Priority.LOW, null));
        assertThrows(NotFoundException.class, () -> f.taskService.changeStatus(id, TaskStatus.DONE));
        assertThrows(NotFoundException.class, () -> f.taskService.deleteTask(id));
        assertTrue(f.taskService.overdueTasks().isEmpty());
        assertEquals("راز", mine.getTitle());
        assertFalse(mine.isDone());
    }

    @Test
    void overdueTasksAreNotDoneWithADeadlineBeforeTodayOrderedByDeadlineThenId() {
        f.tasks.add(new Task(f.tasks.nextId(), f.lists.findById(listId).orElseThrow(), "قدیمی", Priority.LOW, TODAY.minusDays(3)));
        f.tasks.add(new Task(f.tasks.nextId(), f.lists.findById(listId).orElseThrow(), "دیروز-الف", Priority.LOW, TODAY.minusDays(1)));
        f.tasks.add(new Task(f.tasks.nextId(), f.lists.findById(listId).orElseThrow(), "دیروز-ب", Priority.LOW, TODAY.minusDays(1)));
        Task done = new Task(f.tasks.nextId(), f.lists.findById(listId).orElseThrow(), "انجام‌شده", Priority.LOW, TODAY.minusDays(9));
        done.markDone();
        f.tasks.add(done);
        add("امروز", TODAY);
        add("بدون مهلت", null);
        List<String> titles = f.taskService.overdueTasks().stream().map(Task::getTitle).toList();
        assertEquals(List.of("قدیمی", "دیروز-الف", "دیروز-ب"), titles);
    }
}
