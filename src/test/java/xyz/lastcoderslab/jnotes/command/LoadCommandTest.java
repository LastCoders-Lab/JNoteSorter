package xyz.lastcoderslab.jnotes.command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import xyz.lastcoderslab.jnotes.ConsoleTestSupport;
import xyz.lastcoderslab.jnotes.entity.NoteList;
import xyz.lastcoderslab.jnotes.entity.Note;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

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

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void fillsTheRequestedNumberOfNotesFromJson(boolean countFirst) throws IOException {
        String second = VALID_NOTE.replace("План", "Архив");
        Path file = writeJson("[" + VALID_NOTE + "," + second + "]");
        String[] args = countFirst ? new String[]{"1", file.toString()} : new String[]{file.toString(), "1"};

        new LoadCommand().execute(args);

        assertEquals(List.of(expectedNote()), dataManager.getNotes());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/load", "/load 5"})
    void loadsFromTheDefaultFileWithoutAnExplicitPath(String command) throws IOException, InterruptedException {
        Path file = directory.resolve("files/result.json");
        Files.createDirectories(file.getParent());
        String firstFive = String.join(",", Collections.nCopies(5, VALID_NOTE));
        Files.writeString(file, "[" + firstFive + "," + VALID_NOTE.replace("План", "Архив") + "]");

        String executable = File.separatorChar == '\\' ? "java.exe" : "java";
        Path java = Path.of(System.getProperty("java.home"), "bin", executable);
        String classpath = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
        Path log = directory.resolve("load-output.txt");
        Process process = new ProcessBuilder(java.toString(), "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8",
                "-cp", classpath, "xyz.lastcoderslab.jnotes.Main")
                .directory(directory.toFile())
                .redirectErrorStream(true)
                .redirectOutput(log.toFile())
                .start();

        try {
            try (var input = process.getOutputStream()) {
                input.write((command + "\n/exit\n").getBytes(StandardCharsets.UTF_8));
            }
            assertTrue(process.waitFor(15, TimeUnit.SECONDS), "Терминал должен завершиться после /exit");
            String output = Files.readString(log);
            assertEquals(0, process.exitValue(), output);
            String expected = expectedNote().toString();
            assertEquals(5, output.lines().filter(line -> line.contains(expected)).count(), output);
            assertEquals(command.equals("/load"), output.contains("Архив"), output);
        } finally {
            if (process.isAlive()) {
                process.destroyForcibly();
            }
        }
    }

    @Test
    void rejectsTwoCountsWithoutReplacingTheNotes() {
        NoteList previous = storePreviousNotes();

        new LoadCommand().execute(new String[]{"1", "2"});

        assertSame(previous, dataManager.getNotes());
        assertTrue(output().contains("Количество заметок указывается один раз"));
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
    void reportsInvalidPathAndKeepsCurrentData() {
        NoteList previous = storePreviousNotes();

        new LoadCommand().execute(new String[]{"invalid\0path"});

        assertSame(previous, dataManager.getNotes());
        assertTrue(output().contains("Некорректный путь"));
    }

    @Test
    void rejectsADirectory() {
        NoteList previous = storePreviousNotes();

        new LoadCommand().execute(new String[]{directory.toString()});

        assertSame(previous, dataManager.getNotes());
        assertTrue(output().contains("Некорректный путь"));
    }

    @Test
    void reportsAMissingFileWithoutCreatingIt() {
        NoteList previous = storePreviousNotes();
        Path missingFile = directory.resolve("missing/notes.json");

        new LoadCommand().execute(new String[]{missingFile.toString()});

        assertSame(previous, dataManager.getNotes());
        assertTrue(output().contains("Некорректный путь"));
        assertFalse(Files.exists(missingFile.getParent()));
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
