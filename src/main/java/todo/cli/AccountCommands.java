package todo.cli;

import java.util.List;
import todo.model.User;
import todo.service.AccountService;

/** The menu entries of stories 1 to 3. */
final class AccountCommands {

    private final ConsoleIO io;
    private final AccountService accounts;

    AccountCommands(ConsoleIO io, AccountService accounts) {
        this.io = io;
        this.accounts = accounts;
    }

    List<MenuEntry> guestEntries() {
        return List.of(
                new MenuEntry("1", "ثبت‌نام", this::register),
                new MenuEntry("2", "ورود", this::login));
    }

    MenuEntry logoutEntry() {
        return new MenuEntry("10", "خروج از حساب", this::logout);
    }

    private void register() {
        String username = io.ask("نام کاربری: ");
        String password = io.ask("رمز عبور: ");
        accounts.register(username, password);
        io.say("ثبت‌نام با موفقیت انجام شد؛ اکنون می‌توانید وارد شوید");
    }

    private void login() {
        String username = io.ask("نام کاربری: ");
        String password = io.ask("رمز عبور: ");
        User user = accounts.login(username, password);
        io.say("ورود با موفقیت انجام شد. خوش آمدید، " + user.getUsername());
    }

    private void logout() {
        accounts.logout();
        io.say("از حساب خارج شدید");
    }
}
