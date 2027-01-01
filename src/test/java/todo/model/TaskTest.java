package todo.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class TaskTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 3, 10);
    private final User ali = new User("ali", PasswordHash.of("secret12"));
    private final User sara = new User("sara", PasswordHash.of("secret12"));
    private final TaskList list = new TaskList(1, "خرید", ali);

    private Task task(LocalDate deadline) {
        return new Task(1, list, "شیر", Priority.LOW, deadline);
    }

    @Test
    void aNewTaskIsNotDone() {
        Task task = task(null);
        assertEquals(TaskStatus.NOT_DONE, task.getStatus());
        assertFalse(task.isDone());
    }

    @Test
    void markingDoneAndBackChangesTheStatus() {
        Task task = task(null);
        task.markDone();
        assertTrue(task.isDone());
        task.markNotDone();
        assertFalse(task.isDone());
    }

    @Test
    void overdueMeansNotDoneWithADeadlineBeforeToday() {
        assertTrue(task(TODAY.minusDays(1)).isOverdue(TODAY));
        assertFalse(task(TODAY).isOverdue(TODAY), "a deadline of today is not overdue yet");
        assertFalse(task(TODAY.plusDays(1)).isOverdue(TODAY));
        assertFalse(task(null).isOverdue(TODAY), "no deadline, never overdue");
    }

    @Test
    void aDoneTaskIsNeverOverdue() {
        Task task = task(TODAY.minusDays(5));
        task.markDone();
        assertFalse(task.isOverdue(TODAY));
    }

    @Test
    void editReplacesTheValuesAndNullRemovesTheDeadline() {
        Task task = task(TODAY);
        task.edit("نان", Priority.HIGH, null);
        assertEquals("نان", task.getTitle());
        assertEquals(Priority.HIGH, task.getPriority());
        assertNull(task.getDeadline());
    }

    @Test
    void aTaskBelongsToTheOwnerOfItsList() {
        assertTrue(task(null).isOwnedBy(ali));
        assertFalse(task(null).isOwnedBy(sara));
    }

    @Test
    void tasksAreEqualWhenTheirIdsAre() {
        assertEquals(task(null), new Task(1, list, "چیز دیگر", Priority.HIGH, TODAY));
    }
}
