package xyz.lastcoderslab.jnotes.command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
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
    void overwritesFileWithCurrentNotesInTheirOriginalOrder() throws IOException {
        Note[] expected = {note("План", 7), note("Встреча", -3)};
        dataManager.setData(expected.clone());
        Path target = directory.resolve("заметки с пробелами.json");
        JsonCollectionService.writeToFile(target.toString(), new Note[]{note("Архив", 1)});

        new SaveCommand().execute(target.toString().split(" "));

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
    void createsParentDirectoriesAndFileOnSave() throws IOException {
        Note expected = note("План", 7);
        dataManager.setData(new Note[]{expected});
        Path target = directory.resolve("results/json/notes.json");

        new SaveCommand().execute(new String[]{target.toString()});

        assertArrayEquals(new Note[]{expected}, JsonCollectionService.readFromFile(target.toString()));
        assertTrue(output().contains("Ваш массив сохранен в файле: " + target));
    }

    @Test
    void savesSortedNotesAndAppendsMatchesToTheSameFile() throws IOException {
        Note taxi = note("Такси", 8);
        Note plan = note("План", 5);
        Note bank = note("Банк", 2);
        dataManager.setData(new Note[]{taxi, plan, bank, note("Банк", 2)});
        Path target = directory.resolve("results/notes.json");

        input("y\ny\n" + target + "\n");
        new SortCommand().execute(new String[]{"heap", "even"});
        assertArrayEquals(new Note[]{bank, plan, bank, taxi},
                JsonCollectionService.readFromFile(target.toString()));

        input("y\nn\n" + target + "\n");
        new CountCommand(dataManager).execute(new String[]{"0"});
        assertArrayEquals(new Note[]{bank, plan, bank, taxi, bank, bank},
                JsonCollectionService.readFromFile(target.toString()));
    }

    @Test
    void retriesAppendUntilAnExistingValidJsonFileIsEntered() throws IOException {
        Note saved = note("Архив", 1);
        Note match = note("План", 7);
        Path target = directory.resolve("notes.json");
        Path missing = directory.resolve("missing/notes.json");
        Path invalid = Files.writeString(directory.resolve("invalid.json"), "{}");
        JsonCollectionService.writeToFile(target.toString(), new Note[]{saved});
        dataManager.setData(new Note[]{match, note("План", 7)});

        input("y\nn\n\n" + missing + "\n" + directory + "\n" + invalid + "\n" + target + "\n");
        new CountCommand(dataManager).execute(new String[]{"0"});

        assertFalse(Files.exists(missing.getParent()));
        assertEquals("{}", Files.readString(invalid));
        assertTrue(output().contains("Для добавления укажите путь к файлу"));
        assertTrue(output().contains("Ожидается существующий файл: " + missing));
        assertArrayEquals(new Note[]{saved, match, match}, JsonCollectionService.readFromFile(target.toString()));
    }

    @Test
    void doesNotSaveIfThereAreNoNotes() {
        new SaveCommand().execute(new String[0]);

        assertTrue(output().contains("Нет заметок"));
        assertFalse(output().contains("Ваш массив сохранен"));
    }

    @Test
    void reportsDirectoryAsAnInvalidSaveTarget() {
        dataManager.setData(new Note[]{note("Заметка", 1)});

        new SaveCommand().execute(new String[]{directory.toString()});

        assertTrue(output().contains("Ошибка сохранения"));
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
