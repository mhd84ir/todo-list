package todo.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import todo.model.Priority;

/**
 * Reading and printing lines. Besides plain text it turns typed text into whole numbers, priorities and dates;
 * when the text is not valid it prints the reason and throws {@link InputRejectedException}.
 */
public final class ConsoleIO {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private final BufferedReader in;
    private final PrintStream out;

    public ConsoleIO(BufferedReader in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    public void say(String line) {
        out.println(line);
    }

    public void blankLine() {
        out.println();
    }

    /** Prints the prompt and returns the typed line. @throws EndOfInputException when there is no more input */
    public String ask(String prompt) {
        out.print(prompt);
        try {
            String line = in.readLine();
            if (line == null) {
                throw new EndOfInputException();
            }
            return line;
        } catch (IOException e) {
            throw new EndOfInputException();
        }
    }

    public int askNumber(String prompt) {
        String text = ask(prompt).trim();
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            say("شناسه باید یک عدد صحیح باشد");
            throw new InputRejectedException();
        }
    }

    public Priority askPriority(String prompt) {
        return Priority.fromInput(ask(prompt)).orElseThrow(() -> {
            say("اولویت باید یکی از «کم»، «متوسط» یا «زیاد» باشد");
            return new InputRejectedException();
        });
    }

    /** Reads a deadline; an empty answer means "none" and gives null. */
    public LocalDate askDeadline(String prompt) {
        String text = ask(prompt).trim();
        if (text.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(text, DATE_FORMAT);
        } catch (DateTimeParseException e) {
            say("قالب مهلت نادرست است؛ تاریخ میلادی را به‌صورت yyyy-MM-dd وارد کنید");
            throw new InputRejectedException();
        }
    }
}
