package todo.cli;

/**
 * The user typed something that is not a valid whole number, priority or date. The message has already been
 * printed; the menu only has to abandon the current command.
 */
final class InputRejectedException extends RuntimeException {

    InputRejectedException() {
        super(null, null, false, false);
    }
}
