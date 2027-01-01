package todo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Behaviour tests: every scenario in src/test/resources/scenarios is played and its output must equal the
 * recorded transcript. The transcripts were recorded on version 1 (tag v1-initial), so these tests state what
 * "the behaviour of every user story" is and make sure a refactoring does not change it.
 *
 * <p>To record a transcript for a new scenario: {@code mvn -o test -Dtodo.record=true}.
 */
class ScenarioTest {

    private static final Path DIR = Path.of("src", "test", "resources", "scenarios");

    static Stream<Path> scenarios() throws IOException {
        try (Stream<Path> files = Files.list(DIR)) {
            List<Path> inputs = files.filter(p -> p.getFileName().toString().endsWith(".in")).sorted().toList();
            return inputs.stream();
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("scenarios")
    void outputEqualsRecordedTranscript(Path input) throws IOException {
        String actual = ScenarioPlayer.play(Files.readString(input, StandardCharsets.UTF_8));
        Path golden = Path.of(input.toString().replaceAll("\\.in$", ".out"));
        if (Boolean.getBoolean("todo.record")) {
            Files.writeString(golden, actual, StandardCharsets.UTF_8);
            return;
        }
        assertTrue(Files.exists(golden), "no recorded transcript " + golden + " (record it with -Dtodo.record=true)");
        assertEquals(Files.readString(golden, StandardCharsets.UTF_8), actual);
    }
}
