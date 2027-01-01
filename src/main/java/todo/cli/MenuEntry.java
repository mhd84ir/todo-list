package todo.cli;

/** One line of a menu: the key the user types, the text shown and what happens. */
public record MenuEntry(String key, String label, Runnable action) {
}
