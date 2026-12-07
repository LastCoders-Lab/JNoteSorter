package xyz.lastcoderslab.jnotes.command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import xyz.lastcoderslab.jnotes.ConsoleTestSupport;
import xyz.lastcoderslab.jnotes.collection.NoteList;
import xyz.lastcoderslab.jnotes.entity.Note;
import xyz.lastcoderslab.jnotes.json.JsonCollectionService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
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
    void sortsCountsSavesAndReloadsTheSameSequence() throws IOException {
        List<Note> original = List.of(note("Такси", 8), note("План", 5),
                note("Банк", 2), note("Банк", 2));
        List<Note> expected = List.of(original.get(2), original.get(1), original.get(3), original.get(0));
        dataManager.fillNotes(original.size(), original::get);
        NoteList stored = dataManager.getNotes();
        Path target = Files.createFile(directory.resolve("round-trip.json"));
        String[] path = {target.toString()};

        input("n\n");
        new SortCommand().execute(new String[]{"heap", "even"});
        input("n\n");
        new CountCommand(dataManager).execute(new String[]{"0"});
        new SaveCommand().execute(path);

        assertSame(stored, dataManager.getNotes());
        assertEquals(expected, stored);
        assertSame(original.get(1), stored.get(1));
        assertTrue(output().contains("Вхождений заметки [0]: 2"));

        new LoadCommand().execute(path);

        assertNotSame(stored, dataManager.getNotes());
        assertEquals(expected, dataManager.getNotes());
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
