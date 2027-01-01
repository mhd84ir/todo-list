package todo.cli;

/** The input stream ended; the application leaves its menu loop. */
final class EndOfInputException extends RuntimeException {

    EndOfInputException() {
        super(null, null, false, false);
    }
}
