package todo.model;

/** Whether a task is finished. */
public enum TaskStatus {
    NOT_DONE("انجام‌نشده"),
    DONE("انجام‌شده");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
