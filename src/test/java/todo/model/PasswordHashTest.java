package todo.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordHashTest {

    @Test
    void matchesOnlyTheOriginalPassword() {
        PasswordHash hash = PasswordHash.of("secret12");
        assertTrue(hash.matches("secret12"));
        assertFalse(hash.matches("secret13"));
        assertFalse(hash.matches(""));
    }

    @Test
    void everyHashUsesItsOwnSaltSoTwoHashesOfTheSamePasswordDiffer() {
        assertNotEquals(PasswordHash.of("secret12"), PasswordHash.of("secret12"));
    }

    @Test
    void aHashEqualsItself() {
        PasswordHash hash = PasswordHash.of("secret12");
        assertEquals(hash, hash);
        assertEquals(hash.hashCode(), hash.hashCode());
    }

    @Test
    void theTextFormHidesEverything() {
        assertEquals("PasswordHash[hidden]", PasswordHash.of("secret12").toString());
    }
}
