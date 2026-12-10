package xyz.lastcoderslab.jnotes.command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import xyz.lastcoderslab.jnotes.ConsoleTestSupport;
import xyz.lastcoderslab.jnotes.entity.NoteList;
import xyz.lastcoderslab.jnotes.entity.Note;
import xyz.lastcoderslab.jnotes.manager.JsonCollectionService;
import xyz.lastcoderslab.jnotes.manager.DataManager;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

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
        Path target = directory.resolve("заметки с пробелами-add.json");
        JsonCollectionService.writeToFile(target.toString(), new Note[]{note("Архив", 1)});

        new SaveCommand().execute(target.toString().split(" "));

        assertArrayEquals(expected, JsonCollectionService.readFromFile(target.toString()));
        assertTrue(output().contains("Ваш массив сохранен в файле: " + target));
    }

    @ParameterizedTest
    @ValueSource(strings = {"add %s", "%s add"})
    void appendsWithAddBeforeOrAfterThePath(String arguments) throws IOException {
        Note saved = note("Архив", 1);
        Note first = note("Встреча", 2);
        Note second = note("План", 7);
        dataManager.setData(new Note[]{first, second});
        Path target = directory.resolve("заметки с пробелами.json");
        JsonCollectionService.writeToFile(target.toString(), new Note[]{saved});

        new SaveCommand().execute(arguments.formatted(target).split(" "));

        assertArrayEquals(new Note[]{saved, first, second}, JsonCollectionService.readFromFile(target.toString()));
    }

    @Test
    void appendRejectsAMissingFileWithoutCreatingItsDirectory() {
        dataManager.setData(new Note[]{note("План", 7)});
        Path target = directory.resolve("missing/notes.json");

        new SaveCommand().execute(new String[]{"add", target.toString()});

        assertFalse(Files.exists(target.getParent()));
        assertTrue(output().contains("Ожидается существующий файл: " + target));
        assertFalse(output().contains("Ваш массив сохранен"));
    }

    @ParameterizedTest
    @CsvSource({
            "/save, add", "/sort, add", "/count, add",
            "/save, overwrite", "/sort, overwrite", "/count, overwrite",
            "/save, absolute"
    })
    void createsDefaultFileAndWritesInTheRequestedMode(String command, String mode)
            throws IOException, InterruptedException {
        String executable = File.separatorChar == '\\' ? "java.exe" : "java";
        Path java = Path.of(System.getProperty("java.home"), "bin", executable);
        String classpath = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
        Path log = directory.resolve("console.log");

        // отдельная JVM запускается во временной папке
        Process process = new ProcessBuilder(java.toString(), "-Dstdout.encoding=UTF-8",
                "-Dstderr.encoding=UTF-8", "-cp", classpath,
                DefaultFileScenario.class.getName(), command, mode)
                .directory(directory.toFile())
                .redirectErrorStream(true)
                .redirectOutput(log.toFile())
                .start();
        try {
            assertTrue(process.waitFor(15, TimeUnit.SECONDS), "Сценарий сохранения не завершился");
            assertEquals(0, process.exitValue(), new String(Files.readAllBytes(log), StandardCharsets.UTF_8));
        } finally {
            if (process.isAlive()) {
                process.destroyForcibly();
            }
        }

        Note[] expected = mode.equals("overwrite") ? new Note[]{note("План", 8)}
                : new Note[]{note("План", 7), note("План", 8)};
        assertArrayEquals(expected,
                JsonCollectionService.readFromFile(directory.resolve("files/result.json").toString()));
    }

    public static final class DefaultFileScenario {
        public static void main(String[] args) {
            DataManager dataManager = DataManager.getInstance();
            boolean overwrite = args[1].equals("overwrite");
            String path = args[1].equals("absolute") ? Path.of("files/result.json").toAbsolutePath().toString() : "";
            String confirmation = overwrite ? "y\ny\n" : "y\nn\n";
            String[] saveArguments = overwrite ? new String[0] : new String[]{"add", path};
            for (int number : new int[]{7, 8}) {
                dataManager.setData(new Note[]{note("План", number)});
                System.setIn(new ByteArrayInputStream((confirmation + path + "\n").getBytes(StandardCharsets.UTF_8)));
                switch (args[0]) {
                    case "/save" -> new SaveCommand().execute(saveArguments);
                    case "/sort" -> new SortCommand().execute(new String[]{"merge"});
                    case "/count" -> new CountCommand(dataManager).execute(new String[]{"0"});
                    default -> throw new IllegalArgumentException(args[0]);
                }
            }
        }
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

        input("y\nn\n" + missing + "\n" + directory + "\n" + invalid + "\n" + target + "\n");
        new CountCommand(dataManager).execute(new String[]{"0"});

        assertFalse(Files.exists(missing.getParent()));
        assertEquals("{}", Files.readString(invalid));
        assertEquals(4, output().lines()
                .filter(line -> line.contains("нажмите Enter для files/result.json"))
                .count());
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
