package todo.cli;

import java.util.List;
import java.util.function.Supplier;
import todo.service.ServiceException;

/**
 * Shows a list of entries, reads the user's choice and runs the chosen entry. A rejected operation
 * ({@link ServiceException}) is reported by printing its reason; invalid typed input has been reported
 * already when {@link InputRejectedException} arrives.
 */
final class Menu {

    private final ConsoleIO io;
    private final Supplier<String> title;
    private final List<MenuEntry> entries;

    Menu(ConsoleIO io, Supplier<String> title, List<MenuEntry> entries) {
        this.io = io;
        this.title = title;
        this.entries = entries;
    }

    void showAndRun() {
        io.blankLine();
        io.say("=== " + title.get() + " ===");
        for (MenuEntry entry : entries) {
            io.say(entry.key() + ") " + entry.label());
        }
        String choice = io.ask("انتخاب شما: ");
        MenuEntry chosen = entries.stream().filter(entry -> entry.key().equals(choice)).findFirst().orElse(null);
        if (chosen == null) {
            io.say("گزینه‌ی نامعتبر است");
            return;
        }
        try {
            chosen.action().run();
        } catch (InputRejectedException e) {
            // the reason was printed where the input was read
        } catch (ServiceException e) {
            io.say(e.getMessage());
        }
    }
}
