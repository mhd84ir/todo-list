package todo.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import todo.model.User;
import todo.service.AuthenticationException;
import todo.service.ConflictException;
import todo.service.ValidationException;

/** Stories 1 to 3. */
class DefaultAccountServiceTest {

    private final ServiceFixture f = new ServiceFixture();

    @Test
    void registrationTrimsTheUsernameAndStoresTheUser() {
        User user = f.accounts.register("  ali  ", "secret12");
        assertEquals("ali", user.getUsername());
        assertTrue(f.users.findByUsername("ali").isPresent());
    }

    @Test
    void registrationDoesNotLogIn() {
        f.accounts.register("ali", "secret12");
        assertTrue(f.accounts.currentUser().isEmpty());
    }

    @Test
    void thePasswordIsKeptOnlyAsAHash() {
        User user = f.accounts.register("ali", "secret12");
        assertTrue(user.passwordMatches("secret12"));
        assertFalse(user.passwordMatches("secret13"));
        assertFalse(user.toString().contains("secret12"));
    }

    @Test
    void usernameMustNotBeEmptyAfterTrimming() {
        assertThrows(ValidationException.class, () -> f.accounts.register("   ", "secret12"));
        assertThrows(ValidationException.class, () -> f.accounts.register(null, "secret12"));
    }

    @Test
    void passwordIsRequiredAndNeedsEightCharacters() {
        assertThrows(ValidationException.class, () -> f.accounts.register("ali", ""));
        assertThrows(ValidationException.class, () -> f.accounts.register("ali", "1234567"));
        assertTrue(f.users.findByUsername("ali").isEmpty(), "a rejected registration stores nothing");
        f.accounts.register("ali", "12345678");
    }

    @Test
    void usernameMustBeUniqueAfterTrimming() {
        f.accounts.register("ali", "secret12");
        assertThrows(ConflictException.class, () -> f.accounts.register(" ali ", "another99"));
    }

    @Test
    void loginStartsASession() {
        f.accounts.register("ali", "secret12");
        User user = f.accounts.login(" ali ", "secret12");
        assertEquals(user, f.accounts.currentUser().orElseThrow());
    }

    @Test
    void wrongCredentialsKeepTheUserAGuest() {
        f.accounts.register("ali", "secret12");
        assertThrows(AuthenticationException.class, () -> f.accounts.login("ali", "wrong-pass"));
        assertThrows(AuthenticationException.class, () -> f.accounts.login("nobody", "secret12"));
        assertTrue(f.accounts.currentUser().isEmpty());
    }

    @Test
    void theSameMessageIsUsedForAWrongUsernameAndAWrongPassword() {
        f.accounts.register("ali", "secret12");
        String wrongPassword = assertThrows(AuthenticationException.class, () -> f.accounts.login("ali", "x")).getMessage();
        String wrongUser = assertThrows(AuthenticationException.class, () -> f.accounts.login("bob", "secret12")).getMessage();
        assertEquals(wrongPassword, wrongUser);
    }

    @Test
    void logoutEndsTheSession() {
        f.loginAs("ali");
        f.accounts.logout();
        assertTrue(f.accounts.currentUser().isEmpty());
    }
}
