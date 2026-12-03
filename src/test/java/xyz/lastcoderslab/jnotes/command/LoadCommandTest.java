package xyz.lastcoderslab.jnotes.command;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import xyz.lastcoderslab.jnotes.entity.Note;
import xyz.lastcoderslab.jnotes.json.JsonCollectionService;
import xyz.lastcoderslab.jnotes.manager.DataManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoadCommandTest {
    private static final String VALID_NOTE = """
            {"title":"План","number":7,"date":"2026-12-03T10:30:45.123"}
            """;

    @TempDir
    Path directory;

    private final DataManager dataManager = DataManager.getInstance();
    private final Note[] originalData = dataManager.getData();

    @AfterEach
    void restoreOriginalData() {
        dataManager.setData(originalData);
    }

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
    }

    // запись сохраняет дату строкой, которую загрузчик может прочитать обратно
    @Test
    void savesDatesAsIsoStringsAndReadsThemBack() throws IOException {
        Path file = directory.resolve("saved.json");
        Note[] notes = {expectedNote()};

        JsonCollectionService.writeToFile(file.toString(), notes);

        assertTrue(Files.readString(file).contains("\"2026-12-03T10:30:45.123\""));
        assertArrayEquals(notes, JsonCollectionService.readFromFile(file.toString()));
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
