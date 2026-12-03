package xyz.lastcoderslab.jnotes.command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import xyz.lastcoderslab.jnotes.ConsoleTestSupport;
import xyz.lastcoderslab.jnotes.entity.Note;
import xyz.lastcoderslab.jnotes.json.JsonCollectionService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SaveCommandTest extends ConsoleTestSupport {
    @TempDir
    Path directory;

    @Test
    void savesCurrentNotesInTheirOriginalOrder() throws IOException {
        Note[] expected = {note("План", 7), note("Встреча", -3)};
        dataManager.setData(expected.clone());
        Path target = Files.createFile(directory.resolve("заметки с пробелами.json"));

        new SaveCommand().execute(new String[]{target.toString()});

        assertArrayEquals(expected, JsonCollectionService.readFromFile(target.toString()));
        assertTrue(output().contains("Ваш массив сохранен в файле: " + target));
    }

    @Test
    void requestsAnArgumentWhenPathIsOmitted() {
        new SaveCommand().execute(new String[0]);

        assertTrue(output().contains("Не хватает аргументов"));
        assertFalse(output().contains("Ваш массив сохранен"));
    }

    @ParameterizedTest
    @ValueSource(strings = {".", "missing.json"})
    void reportsDirectoryOrMissingFile(String name) {
        dataManager.setData(new Note[]{note("Заметка", 1)});

        new SaveCommand().execute(new String[]{directory.resolve(name).toString()});

        assertTrue(output().contains("Некорректный путь"));
        assertFalse(output().contains("Ваш массив сохранен"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void leavesFileIntactWhenThereAreNoNotes(Note[] notes) throws IOException {
        Path target = Files.writeString(directory.resolve("saved.json"), "[]");
        dataManager.setData(notes);

        new SaveCommand().execute(new String[]{target.toString()});

        assertEquals("[]", Files.readString(target));
        assertTrue(output().contains("Нет заметок"));
        assertFalse(output().contains("Ваш массив сохранен"));
    }
}
