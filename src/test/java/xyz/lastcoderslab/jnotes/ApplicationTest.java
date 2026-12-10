package xyz.lastcoderslab.jnotes;

import org.jline.reader.Candidate;
import org.jline.reader.ParsedLine;
import org.jline.reader.Parser;
import org.jline.reader.impl.DefaultParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import xyz.lastcoderslab.jnotes.entity.Note;
import xyz.lastcoderslab.jnotes.manager.JsonCollectionService;
import xyz.lastcoderslab.jnotes.tools.TextColor;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.SequenceInputStream;
import java.nio.charset.Charset;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApplicationTest extends ConsoleTestSupport {
    @Test
    void showsTheAvailableCommandsAndExits() {
        input("/exit\n");

        Main.main(new String[0]);

        String text = output();
        assertTrue(text.contains("Доступные команды"));
        for (String command : List.of("/generate", "/manual", "/load", "/save", "/sort",
                "/count", "/benchmark", "/help", "/exit")) {
            assertTrue(text.contains(command), command);
        }
        assertTrue(text.contains("|~~~~~~~~~~~~~~~~~~~~~~~|" + TextColor.RESET + System.lineSeparator()));
        assertTrue(text.contains(TextColor.YEllOW.format("/save") + TextColor.BLUE.format(" [путь] [add]")));
        assertTrue(text.contains("Bye!"));
    }

    @Test
    void helpPrintsTheSameCommandListAfterGeneratingNotes() {
        enterLines("/generate 1", "/help", "/exit");

        Main.main(new String[0]);

        String text = output();
        String heading = TextColor.BOLD.format("Доступные команды:");
        int firstHelp = text.indexOf(heading);
        int generated = text.indexOf("Ваш массив:");
        int repeatedHelp = text.lastIndexOf(heading);
        int exit = text.indexOf(TextColor.BOLD.format("Bye!"));
        assertTrue(firstHelp >= 0 && firstHelp < generated && generated < repeatedHelp && repeatedHelp < exit);
        String help = text.substring(repeatedHelp, exit);
        assertEquals(text.substring(firstHelp, generated), help);
        assertTrue(help.contains("[merge|quick|heap] [title|number|date]... [even] [desc]"));
        assertTrue(help.contains("Без алгоритма используется merge. Без полей — заголовок, номер, дата."));
        assertTrue(help.contains("desc — по убыванию, по умолчанию — по возрастанию."));
        assertTrue(help.contains("even (доп. задание 1) — сортирует только заметки с чётным номером."));
        assertFalse(help.contains("/sort heap number date"));
    }

    @ParameterizedTest
    @CsvSource({
            "'/sort ', 'merge quick heap title number date even desc'",
            "'/sort heap number ', 'title date even desc'",
            "'/sort even date ', 'title number desc'",
            "'/sort desc number ', 'title date even'"
    })
    void suggestsSortArgumentsForTheCurrentPosition(String command, String expected) {
        ParsedLine line = new DefaultParser().parse(command, command.length(), Parser.ParseContext.COMPLETE);
        List<Candidate> candidates = new ArrayList<>();

        new Application().completeCommand(null, line, candidates);

        assertEquals(Set.of(expected.split(" ")),
                candidates.stream().map(Candidate::value).collect(Collectors.toSet()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"\"", "'"})
    void loadsAQuotedPathWithSpacesAndASeparateCount(String quote, @TempDir Path directory) throws IOException {
        Note first = note("Первая", 1);
        Path file = directory.resolve("notes archive.json");
        JsonCollectionService.writeNotesToFile(file.toString(), List.of(first, note("Вторая", 2)));
        enterLines("/load " + quote + file + quote + " 1", "/exit");

        Main.main(new String[0]);

        assertEquals(List.of(first), dataManager.getNotes());
        assertTrue(output().contains("Bye!"));
    }

    @Test
    void acceptsCommandsAfterErrorsAndSharesManualInputBetweenSortAndCount() {
        enterLines("sort", "/unknown", "/manual", "4",
                "Eight", "8", "2026-12-03 10:00",
                "Odd", "5", "2026-12-03 10:00",
                "Two", "2", "2026-12-03 10:00",
                "Two", "2", "2026-12-03 10:00",
                "/sort merge even", "n", "/count 0", "n", "/exit");

        Main.main(new String[0]);

        String text = output();
        assertEquals(2, text.lines().filter(line -> line.contains("ERROR:")).count());
        assertTrue(text.contains("Целевая заметка [0]: " + note("Two", 2)));
        assertTrue(text.contains("Вхождений заметки [0]: 2"));
        assertTrue(text.contains("Bye!"));
        assertEquals(List.of(note("Two", 2), note("Odd", 5), note("Two", 2), note("Eight", 8)),
                dataManager.getNotes());
    }

    @ParameterizedTest
    @CsvSource({"'/sort heap number', false", "'/count 0', true"})
    void handlesTheNextCommandWhileWaitingForASaveAnswer(String initialCommand, boolean confirmSave) {
        dataManager.setData(new Note[]{note("План", 2)});
        List<String> lines = new ArrayList<>();
        lines.add(initialCommand);
        if (confirmSave) {
            lines.add("y");
        }
        lines.addAll(List.of("/sort heap numder", "/sort heap number", "n", "/exit"));
        enterLines(lines.toArray(String[]::new));

        Main.main(new String[0]);

        String text = output();
        int cancelled = text.indexOf("Сохранение отменено.");
        int typo = text.indexOf("Неизвестный аргумент сортировки «numder»");
        int sorted = text.lastIndexOf("Отсортированные заметки:");
        assertTrue(cancelled >= 0 && cancelled < typo && typo < sorted, text);
        assertFalse(text.contains("Некорректный ввод. Введите y (yes) или n (no)."), text);
        assertTrue(text.contains("Bye!"), text);
    }

    // в интерактивной консоли каждое нажатие Enter передаёт очередную строку
    private void enterLines(String... lines) {
        List<InputStream> inputLines = Arrays.stream(lines)
                .<InputStream>map(line -> new ByteArrayInputStream((line + "\n").getBytes(Charset.defaultCharset())))
                .toList();
        System.setIn(new SequenceInputStream(Collections.enumeration(inputLines)));
    }
}
