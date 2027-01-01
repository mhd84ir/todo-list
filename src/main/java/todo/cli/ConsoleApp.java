package todo.cli;

import java.util.ArrayList;
import java.util.List;
import todo.service.AccountService;
import todo.service.TaskListService;
import todo.service.TaskService;

/**
 * The console application: chooses the guest or the user menu, depending on whether somebody is logged in, and
 * keeps showing it until the user leaves or the input ends. It only talks to the service interfaces.
 */
public final class ConsoleApp {

    private final Menu guestMenu;
    private final Menu userMenu;
    private final AccountService accounts;
    private final ConsoleIO io;
    private boolean running = true;

    public ConsoleApp(ConsoleIO io, AccountService accounts, TaskListService lists, TaskService tasks) {
        this.io = io;
        this.accounts = accounts;
        AccountCommands accountCommands = new AccountCommands(io, accounts);
        MenuEntry exit = new MenuEntry("0", "خروج از برنامه", this::quit);

        List<MenuEntry> guestEntries = new ArrayList<>(accountCommands.guestEntries());
        guestEntries.add(exit);
        this.guestMenu = new Menu(io, () -> "مدیریت کارهای روزانه", guestEntries);

        List<MenuEntry> userEntries = new ArrayList<>();
        userEntries.addAll(new ListCommands(io, lists).entries());
        userEntries.addAll(new TaskCommands(io, tasks).entries());
        userEntries.add(accountCommands.logoutEntry());
        userEntries.add(exit);
        this.userMenu = new Menu(io, () -> "منوی کاربر: " + accounts.currentUser().orElseThrow().getUsername(), userEntries);
    }

    /** Runs the menu loop until the user leaves or the input ends. */
    public void run() {
        try {
            while (running) {
                (accounts.currentUser().isEmpty() ? guestMenu : userMenu).showAndRun();
            }
        } catch (EndOfInputException e) {
            io.blankLine();
        }
    }

    private void quit() {
        io.say("خدانگهدار");
        running = false;
    }
}
