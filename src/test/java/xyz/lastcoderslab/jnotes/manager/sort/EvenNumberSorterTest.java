package xyz.lastcoderslab.jnotes.manager.sort;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import xyz.lastcoderslab.jnotes.entity.NoteList;
import xyz.lastcoderslab.jnotes.entity.Note;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class EvenNumberSorterTest {
    private static final LocalDateTime DATE = LocalDateTime.of(2026, 12, 2, 12, 0);

    static Stream<Named<SortStrategy>> strategies() {
        return SortStrategies.available().entrySet().stream()
                .map(entry -> Named.of(entry.getKey(), entry.getValue()));
    }

    // сортирует чётные по номеру и сохраняет ссылки на нечётные на тех же индексах
    @ParameterizedTest(name = "{0}")
    @MethodSource("strategies")
    void sortsEvenNumbersWhileKeepingOddPositions(SortStrategy strategy) {
        Note eight = note("Аптека", 8);
        Note five = note("Покупки", 5);
        Note two = note("Встреча", 2);
        Note seven = note("План", 7);
        Note four = note("Банк", 4);
        NoteList notes = NoteList.wrap(new Note[]{eight, five, two, seven, four});

        EvenNumberSorter.sort(notes, strategy);

        assertEquals(List.of(two, five, four, seven, eight), notes);
        assertSame(five, notes.get(1));
        assertSame(seven, notes.get(3));
    }

    // учитывает ноль и отрицательные чётные числа
    @ParameterizedTest(name = "{0}")
    @MethodSource("strategies")
    void sortsAllEvenNumbersIncludingZeroAndNegativeValues(SortStrategy strategy) {
        Note eight = note("Аптека", 8);
        Note zero = note("Банк", 0);
        Note minusFour = note("Встреча", -4);
        Note two = note("План", 2);
        NoteList notes = NoteList.wrap(new Note[]{eight, zero, minusFour, two});

        EvenNumberSorter.sort(notes, strategy);

        assertEquals(List.of(minusFour, zero, two, eight), notes);
    }

    // сохраняет оба экземпляра с одинаковым чётным номером
    @ParameterizedTest(name = "{0}")
    @MethodSource("strategies")
    void keepsBothNotesWithSameEvenNumber(SortStrategy strategy) {
        Note firstEight = note("Банк", 8);
        Note secondEight = note("Аптека", 8);
        Note three = note("Встреча", 3);
        Note two = note("План", 2);
        NoteList notes = NoteList.wrap(new Note[]{firstEight, three, secondEight, two});

        EvenNumberSorter.sort(notes, strategy);

        assertSame(two, notes.get(0));
        assertSame(three, notes.get(1));
        assertTrue((notes.get(2) == firstEight && notes.get(3) == secondEight)
                || (notes.get(2) == secondEight && notes.get(3) == firstEight));
    }

    // не вызывает стратегию, если переставлять нечего
    @Test
    void skipsListsWithFewerThanTwoEvenNotes() {
        Note five = note("Банк", 5);
        Note three = note("Аптека", 3);
        Note two = note("План", 2);
        NoteList empty = NoteList.withSize(0);
        NoteList oddsOnly = NoteList.wrap(new Note[]{five, three});
        NoteList oneEven = NoteList.wrap(new Note[]{five, two, three});
        SortStrategy unexpectedStrategy = (notes, order) -> fail("сортировка здесь не нужна");

        EvenNumberSorter.sort(empty, unexpectedStrategy);
        EvenNumberSorter.sort(oddsOnly, unexpectedStrategy);
        EvenNumberSorter.sort(oneEven, unexpectedStrategy);

        assertTrue(empty.isEmpty());
        assertEquals(List.of(five, three), oddsOnly);
        assertEquals(List.of(five, two, three), oneEven);
    }

    private static Note note(String title, int number) {
        return Note.builder()
                .title(title)
                .number(number)
                .date(DATE)
                .build();
    }
}
