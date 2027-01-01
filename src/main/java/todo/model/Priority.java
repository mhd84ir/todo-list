package todo.model;

import java.util.Optional;

/** Importance of a task; the labels are what the user types and reads. */
public enum Priority {
    LOW("کم"),
    MEDIUM("متوسط"),
    HIGH("زیاد");

    private final String label;

    Priority(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** Reads a priority from user input: the Persian label or the English name, ignoring case and spaces. */
    public static Optional<Priority> fromInput(String text) {
        if (text == null) {
            return Optional.empty();
        }
        String wanted = text.trim();
        for (Priority priority : values()) {
            if (priority.label.equals(wanted) || priority.name().equalsIgnoreCase(wanted)) {
                return Optional.of(priority);
            }
        }
        return Optional.empty();
    }
}
