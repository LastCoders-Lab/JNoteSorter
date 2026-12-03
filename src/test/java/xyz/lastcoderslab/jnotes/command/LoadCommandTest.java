package xyz.lastcoderslab.jnotes.command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import xyz.lastcoderslab.jnotes.ConsoleTestSupport;
import xyz.lastcoderslab.jnotes.entity.Note;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoadCommandTest extends ConsoleTestSupport {
    private static final String VALID_NOTE = """
            {"title":"План","number":7,"date":"2026-12-03T10:30:45.123"}
            """;

    @TempDir
    Path directory;

    // загружает отдельные экземпляры с одинаковыми полями через builder
    @Test
    void loadsNotesWithDatesIntoDataManager() throws IOException {
        Path file = writeJson("[" + VALID_NOTE + "," + VALID_NOTE + "]");

        new LoadCommand().execute(new String[]{file.toString()});

        Note[] loaded = dataManager.getData();
        assertEquals(2, loaded.length);
        assertEquals(expectedNote(), loaded[0]);
        assertEquals(loaded[0], loaded[1]);
        assertNotSame(loaded[0], loaded[1]);
        assertTrue(output().contains("Загружен массив"));
        assertTrue(output().contains("[1] " + loaded[1]));
    }

    // неверная запись не заменяет прежний набор даже после корректной записи
    @ParameterizedTest
    @ValueSource(strings = {
            "{\"title\":\"Дата\",\"number\":2,\"date\":\"2026-02-30T12:00:00\"}",
            "{\"title\":\"Без номера\",\"date\":\"2026-12-03T12:00:00\"}",
            "{\"title\":\"Дробный номер\",\"number\":2.5,\"date\":\"2026-12-03T12:00:00\"}",
            "null"
    })
    void keepsCurrentArrayWhenAnyNoteIsInvalid(String invalidNote) throws IOException {
        Note[] previous = {expectedNote()};
        dataManager.setData(previous);
        Path file = writeJson("[" + VALID_NOTE + "," + invalidNote + "]");

        new LoadCommand().execute(new String[]{file.toString()});

        assertSame(previous, dataManager.getData());
        assertTrue(output().contains("Ошибка чтения JSON"));
        assertFalse(output().contains("Загружен массив"));
    }

    @Test
    void replacesPreviousNotesWithAnEmptyArray() throws IOException {
        dataManager.setData(new Note[]{expectedNote()});
        Path file = writeJson("[]");

        new LoadCommand().execute(new String[]{file.toString()});

        assertArrayEquals(new Note[0], dataManager.getData());
        assertTrue(output().contains("Массив пуст"));
    }

    @Test
    void reportsMissingArgumentAndKeepsCurrentData() {
        Note[] previous = {expectedNote()};
        dataManager.setData(previous);

        new LoadCommand().execute(new String[0]);

        assertSame(previous, dataManager.getData());
        assertTrue(output().contains("Не хватает аргументов"));
    }

    @ParameterizedTest
    @ValueSource(strings = {".", "missing.json"})
    void rejectsDirectoryOrMissingFile(String name) {
        Note[] previous = {expectedNote()};
        dataManager.setData(previous);

        new LoadCommand().execute(new String[]{directory.resolve(name).toString()});

        assertSame(previous, dataManager.getData());
        assertTrue(output().contains("Некорректный путь"));
    }

    private Path writeJson(String json) throws IOException {
        return Files.writeString(directory.resolve("notes.json"), json);
    }

    private static Note expectedNote() {
        return Note.builder()
                .title("План")
                .number(7)
                .date(LocalDateTime.of(2026, 12, 3, 10, 30, 45, 123_000_000))
                .build();
    }
}
