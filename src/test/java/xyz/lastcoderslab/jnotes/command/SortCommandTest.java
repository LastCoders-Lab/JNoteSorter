package xyz.lastcoderslab.jnotes.command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import xyz.lastcoderslab.jnotes.ConsoleTestSupport;
import xyz.lastcoderslab.jnotes.entity.Note;
import xyz.lastcoderslab.jnotes.entity.NoteList;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SortCommandTest extends ConsoleTestSupport {
    private final SortCommand command = new SortCommand();

    // результат сортировки доступен следующей команде
    @ParameterizedTest
    @ValueSource(strings = {"merge", "quick", "heap"})
    void sortsStoredNotesAndPrintsNewOrder(String algorithm) {
        Note last = note("Январь", 2);
        Note second = note("Архив", 8);
        Note first = note("Архив", 3);
        dataManager.setData(new Note[]{last, second, first});
        NoteList stored = dataManager.getNotes();
        input("n\n");

        command.execute(new String[]{algorithm});

        assertSame(stored, dataManager.getNotes());
        assertEquals(List.of(first, second, last), stored);
        assertTrue(output().contains("Отсортированные заметки:"));
        assertTrue(output().contains("[0] " + first));
        assertTrue(output().contains("[2] " + last));
    }

    @Test
    void sortsByNaturalOrderWithoutArguments() {
        Note last = note("Банк", 1, 1);
        Note laterNumber = note("Архив", 8, 1);
        Note laterDate = note("Архив", 2, 3);
        Note first = note("Архив", 2, 2);
        dataManager.setData(new Note[]{last, laterNumber, laterDate, first});
        input("n\n");

        command.execute(new String[0]);

        assertEquals(List.of(first, laterDate, laterNumber, last), dataManager.getNotes());
    }

    @ParameterizedTest
    @CsvSource({"title, 1, 2, 0", "number, 2, 0, 1", "date, 0, 2, 1"})
    void sortsByTheRequestedFieldWithoutAnAlgorithm(String field, int first, int second, int third) {
        Note[] notes = {note("Январь", 6, 1), note("Архив", 8, 3), note("Банк", 2, 2)};
        dataManager.setData(notes.clone());
        input("n\n");

        command.execute(new String[]{field});

        assertEquals(List.of(notes[first], notes[second], notes[third]), dataManager.getNotes());
    }

    @ParameterizedTest
    @ValueSource(strings = {"merge", "quick", "heap"})
    void breaksTiesUsingFieldsInTheRequestedOrder(String algorithm) {
        Note first = note("Архив", 2, 1);
        Note second = note("Банк", 2, 1);
        Note third = note("Аптека", 4, 1);
        Note last = note("Аптека", 1, 2);
        dataManager.setData(new Note[]{third, last, second, first});
        input("n\n");

        command.execute(new String[]{algorithm, "date", "number", "title"});

        assertEquals(List.of(first, second, third, last), dataManager.getNotes());
    }

    // чётные номера меняются местами даже при обратном порядке заголовков
    @ParameterizedTest
    @ValueSource(strings = {"merge", "quick", "heap"})
    void sortsOnlyEvenNumbers(String algorithm) {
        Note eight = note("Архив", 8);
        Note odd = note("Банк", 5);
        Note two = note("Январь", 2);
        dataManager.setData(new Note[]{eight, odd, two});
        NoteList stored = dataManager.getNotes();
        input("n\n");

        command.execute(new String[]{algorithm, "even"});

        assertSame(stored, dataManager.getNotes());
        assertEquals(List.of(two, odd, eight), stored);
        assertSame(odd, stored.get(1));
        assertTrue(output().contains("[0] " + two));
    }

    @Test
    void sortsEvenNotesByAnExplicitFieldAndKeepsTheOddNoteInPlace() {
        Note two = note("Январь", 2, 3);
        Note odd = note("Банк", 5, 2);
        Note eight = note("Архив", 8, 1);
        dataManager.setData(new Note[]{two, odd, eight});
        input("n\n");

        command.execute(new String[]{"heap", "even", "date"});

        assertEquals(List.of(eight, odd, two), dataManager.getNotes());
        assertSame(odd, dataManager.getNotes().get(1));
    }

    @ParameterizedTest
    @ValueSource(strings = {"heap odd", "quick even extra", "merge even even"})
    void showsUsageForInvalidArguments(String arguments) {
        Note[] notes = {note("Январь", 8), note("Архив", 2)};
        dataManager.setData(notes.clone());

        command.execute(arguments.split(" "));

        assertTrue(output().contains("Формат команды: /sort"));
        assertArrayEquals(notes, dataManager.getData());
    }

    @Test
    void listsAvailableAlgorithmsForUnknownName() {
        command.execute(new String[]{"missing"});

        String message = output();
        assertTrue(message.contains("Неизвестный алгоритм"));
        assertTrue(message.contains("merge"));
        assertTrue(message.contains("quick"));
        assertTrue(message.contains("heap"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void reportsWhenThereIsNothingToSort(Note[] notes) {
        dataManager.setData(notes);

        command.execute(new String[]{"heap"});

        assertTrue(output().contains("Нет заметок для сортировки"));
        assertSame(notes, dataManager.getData());
    }

    private static Note note(String title, int number, int day) {
        return Note.builder().title(title).number(number)
                .date(LocalDateTime.of(2026, 12, day, 10, 0)).build();
    }
}
