package xyz.lastcoderslab.jnotes.command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import xyz.lastcoderslab.jnotes.ConsoleTestSupport;
import xyz.lastcoderslab.jnotes.collection.NoteList;
import xyz.lastcoderslab.jnotes.entity.Note;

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

    @ParameterizedTest
    @ValueSource(strings = {"", "heap odd", "quick even extra"})
    void showsUsageForInvalidArguments(String arguments) {
        Note[] notes = {note("Январь", 8), note("Архив", 2)};
        dataManager.setData(notes.clone());

        command.execute(arguments.isEmpty() ? new String[0] : arguments.split(" "));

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
}
