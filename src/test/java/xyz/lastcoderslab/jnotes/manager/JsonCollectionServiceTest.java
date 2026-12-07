package xyz.lastcoderslab.jnotes.manager;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import xyz.lastcoderslab.jnotes.entity.Note;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonCollectionServiceTest {
    @TempDir
    Path directory;

    @Test
    void preservesQuotedTitlesAndIsoDatePrecisionOnRoundTrip() throws IOException {
        Note note = Note.builder()
                .title("План \"А\"\nс продолжением")
                .number(-7)
                .date(LocalDateTime.of(2026, 12, 3, 10, 30, 45, 123_456_789))
                .build();
        Note[] notes = {note};
        Path file = directory.resolve("saved.json");

        JsonCollectionService.writeToFile(file.toString(), notes);

        assertTrue(Files.readString(file).contains("\"2026-12-03T10:30:45.123456789\""));
        assertArrayEquals(notes, JsonCollectionService.readFromFile(file.toString()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"null", "{}", "[] []", "[{"})
    void rejectsInputThatIsNotASingleJsonArray(String json) throws IOException {
        Path file = Files.writeString(directory.resolve("invalid.json"), json);

        assertThrows(IOException.class, () -> JsonCollectionService.readFromFile(file.toString()));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"number\":1,\"date\":\"2026-12-03T10:00\"}",
            "{\"title\":\"  \",\"number\":1,\"date\":\"2026-12-03T10:00\"}",
            "{\"title\":\"Вечер\",\"number\":1,\"date\":null}"
    })
    void reportsTheIndexOfTheIncompleteNote(String incomplete) throws IOException {
        String valid = "{\"title\":\"Утро\",\"number\":0,\"date\":\"2026-12-03T08:15\"}";
        Path file = Files.writeString(directory.resolve("notes.json"), "[" + valid + "," + incomplete + "]");

        IOException error = assertThrows(IOException.class, () -> JsonCollectionService.readFromFile(file.toString()));

        assertTrue(error.getMessage().contains("[1]"));
    }

    @Test
    @ResourceLock(Resources.SYSTEM_ERR)
    void reportsAnErrorWhenTheOutputCannotBeOpened() throws IOException {
        Path file = Files.createFile(directory.resolve("not-a-directory")).resolve("notes.json");
        ByteArrayOutputStream messages = new ByteArrayOutputStream();
        PrintStream original = System.err;
        try (PrintStream captured = new PrintStream(messages, true, StandardCharsets.UTF_8)) {
            System.setErr(captured);
            JsonCollectionService.writeToFile(file.toString(), new Note[0]);
        } finally {
            System.setErr(original);
        }

        assertTrue(messages.toString(StandardCharsets.UTF_8).contains("Ошибка записи JSON"));
    }
}
