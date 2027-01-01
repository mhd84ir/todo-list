package todo;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Plays a recorded scenario against the whole application and returns everything it printed.
 *
 * <p>A scenario is a text file with one input line per line. A line {@code @today yyyy-MM-dd} is not given to the
 * application: it moves the clock to that date at exactly that point of the conversation, which is how overdue
 * tasks are created (a task cannot be added with a deadline in the past). The scenarios start on
 * {@link #START}. The player only uses {@code Main.run}, so it works on every version of the application.
 */
public final class ScenarioPlayer {

    public static final LocalDate START = LocalDate.of(2026, 3, 10);

    private ScenarioPlayer() {
    }

    public static String play(String scenario) {
        SteppingClock clock = new SteppingClock(START);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        Main.run(new ScriptedInput(scenario, clock), out, clock);
        out.flush();
        return bytes.toString(StandardCharsets.UTF_8);
    }

    /** Usage: ScenarioPlayer scenario.in  (writes the transcript to standard output). */
    public static void main(String[] args) throws IOException {
        String transcript = play(Files.readString(Path.of(args[0]), StandardCharsets.UTF_8));
        System.out.write(transcript.getBytes(StandardCharsets.UTF_8));
        System.out.flush();
    }

    /** A clock whose date the scenario can change. */
    private static final class SteppingClock extends Clock {
        private LocalDate date;

        SteppingClock(LocalDate date) {
            this.date = date;
        }

        void moveTo(LocalDate newDate) {
            date = newDate;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return date.atStartOfDay(ZoneOffset.UTC).toInstant();
        }
    }

    /**
     * Hands the scenario to the application in pieces that end at a date change, and never reads ahead past one
     * piece, so the clock moves after the application has consumed the last line before the directive.
     */
    private static final class ScriptedInput extends InputStream {
        private final Deque<Object> parts = new ArrayDeque<>();
        private final SteppingClock clock;
        private ByteArrayInputStream current = new ByteArrayInputStream(new byte[0]);

        ScriptedInput(String scenario, SteppingClock clock) {
            this.clock = clock;
            StringBuilder piece = new StringBuilder();
            List<String> lines = new ArrayList<>(List.of(scenario.split("\n", -1)));
            if (!lines.isEmpty() && lines.get(lines.size() - 1).isEmpty()) {
                lines.remove(lines.size() - 1);
            }
            for (String line : lines) {
                if (line.startsWith("@today ")) {
                    flush(piece);
                    parts.add(LocalDate.parse(line.substring("@today ".length()).trim()));
                } else {
                    piece.append(line).append('\n');
                }
            }
            flush(piece);
        }

        private void flush(StringBuilder piece) {
            if (piece.length() > 0) {
                parts.add(piece.toString().getBytes(StandardCharsets.UTF_8));
                piece.setLength(0);
            }
        }

        @Override
        public int read() {
            byte[] one = new byte[1];
            return read(one, 0, 1) < 0 ? -1 : one[0] & 0xFF;
        }

        @Override
        public int read(byte[] buffer, int offset, int length) {
            while (current.available() == 0) {
                Object next = parts.poll();
                if (next == null) {
                    return -1;
                }
                if (next instanceof LocalDate date) {
                    clock.moveTo(date);
                } else {
                    current = new ByteArrayInputStream((byte[]) next);
                }
            }
            return current.read(buffer, offset, length);
        }

        @Override
        public int available() {
            return 0;
        }
    }
}
