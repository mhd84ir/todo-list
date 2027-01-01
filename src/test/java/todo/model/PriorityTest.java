package todo.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class PriorityTest {

    @Test
    void theLabelsAreTheOnesOfTheUserStory() {
        assertEquals("کم", Priority.LOW.label());
        assertEquals("متوسط", Priority.MEDIUM.label());
        assertEquals("زیاد", Priority.HIGH.label());
    }

    @Test
    void inputMayBeALabelOrAnEnglishNameInAnyCaseWithSpaces() {
        assertEquals(Optional.of(Priority.LOW), Priority.fromInput("کم"));
        assertEquals(Optional.of(Priority.MEDIUM), Priority.fromInput("  medium "));
        assertEquals(Optional.of(Priority.HIGH), Priority.fromInput("HIGH"));
    }

    @Test
    void anythingElseIsEmpty() {
        assertTrue(Priority.fromInput("ضروری").isEmpty());
        assertTrue(Priority.fromInput("").isEmpty());
        assertTrue(Priority.fromInput(null).isEmpty());
    }
}
