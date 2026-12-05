package xyz.lastcoderslab.jnotes.command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import xyz.lastcoderslab.jnotes.ConsoleTestSupport;
import xyz.lastcoderslab.jnotes.collection.NoteList;
import xyz.lastcoderslab.jnotes.entity.Note;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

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

        NoteList loaded = dataManager.getNotes();
        assertEquals(2, loaded.size());
        assertEquals(expectedNote(), loaded.get(0));
        assertEquals(loaded.get(0), loaded.get(1));
        assertNotSame(loaded.get(0), loaded.get(1));
        assertTrue(output().contains("Загружен массив"));
        assertTrue(output().contains("[1] " + loaded.get(1)));
    }

    @Test
    void fillsTheRequestedNumberOfNotesFromJson() throws IOException {
        String second = VALID_NOTE.replace("План", "Архив");
        Path file = writeJson("[" + VALID_NOTE + "," + second + "]");

        new LoadCommand().execute(new String[]{file.toString(), "1"});

        assertEquals(List.of(expectedNote()), dataManager.getNotes());
    }

    @ParameterizedTest
    @ValueSource(strings = {"-1", "2", "1.5", "2147483648"})
    void rejectsInvalidSizesWithoutReplacingTheNotes(String size) throws IOException {
        Path file = writeJson("[" + VALID_NOTE + "]");
        NoteList previous = storePreviousNotes();

        new LoadCommand().execute(new String[]{file.toString(), size});

        assertSame(previous, dataManager.getNotes());
        assertTrue(output().contains("Количество заметок"));
    }

    // неверная запись не заменяет прежний набор даже после корректной записи
    @ParameterizedTest
    @ValueSource(strings = {
            "{\"title\":\"Дата\",\"number\":2,\"date\":\"2026-02-30T12:00:00\"}",
            "{\"title\":\"Без номера\",\"date\":\"2026-12-03T12:00:00\"}",
            "{\"title\":\"Дробный номер\",\"number\":2.5,\"date\":\"2026-12-03T12:00:00\"}",
            "null"
    })
    void keepsCurrentListWhenAnyNoteIsInvalid(String invalidNote) throws IOException {
        NoteList previous = storePreviousNotes();
        Path file = writeJson("[" + VALID_NOTE + "," + invalidNote + "]");

        new LoadCommand().execute(new String[]{file.toString()});

        assertSame(previous, dataManager.getNotes());
        assertTrue(output().contains("Ошибка чтения JSON"));
        assertFalse(output().contains("Загружен массив"));
    }

    @Test
    void replacesPreviousNotesWithAnEmptyList() throws IOException {
        storePreviousNotes();
        Path file = writeJson("[]");

        new LoadCommand().execute(new String[]{file.toString()});

        assertTrue(dataManager.getNotes().isEmpty());
        assertTrue(output().contains("Массив пуст"));
    }

    @Test
    void reportsMissingArgumentAndKeepsCurrentData() {
        NoteList previous = storePreviousNotes();

        new LoadCommand().execute(new String[0]);

        assertSame(previous, dataManager.getNotes());
        assertTrue(output().contains("Не хватает аргументов"));
    }

    @ParameterizedTest
    @ValueSource(strings = {".", "missing.json"})
    void rejectsDirectoryOrMissingFile(String name) {
        NoteList previous = storePreviousNotes();

        new LoadCommand().execute(new String[]{directory.resolve(name).toString()});

        assertSame(previous, dataManager.getNotes());
        assertTrue(output().contains("Некорректный путь"));
    }

    private Path writeJson(String json) throws IOException {
        return Files.writeString(directory.resolve("notes.json"), json);
    }

    private NoteList storePreviousNotes() {
        dataManager.fillNotes(1, index -> expectedNote());
        return dataManager.getNotes();
    }

    private static Note expectedNote() {
        return Note.builder()
                .title("План")
                .number(7)
                .date(LocalDateTime.of(2026, 12, 3, 10, 30, 45, 123_000_000))
                .build();
    }
}
