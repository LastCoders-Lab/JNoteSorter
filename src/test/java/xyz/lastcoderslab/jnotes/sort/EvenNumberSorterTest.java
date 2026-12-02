package xyz.lastcoderslab.jnotes.sort;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import xyz.lastcoderslab.jnotes.entity.Note;

import java.time.LocalDateTime;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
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
        Note[] notes = {eight, five, two, seven, four};

        EvenNumberSorter.sort(notes, strategy);

        assertArrayEquals(new Note[]{two, five, four, seven, eight}, notes);
        assertSame(five, notes[1]);
        assertSame(seven, notes[3]);
    }

    // учитывает ноль и отрицательные чётные числа
    @ParameterizedTest(name = "{0}")
    @MethodSource("strategies")
    void sortsAllEvenNumbersIncludingZeroAndNegativeValues(SortStrategy strategy) {
        Note eight = note("Аптека", 8);
        Note zero = note("Банк", 0);
        Note minusFour = note("Встреча", -4);
        Note two = note("План", 2);
        Note[] notes = {eight, zero, minusFour, two};

        EvenNumberSorter.sort(notes, strategy);

        assertArrayEquals(new Note[]{minusFour, zero, two, eight}, notes);
    }

    // сохраняет оба экземпляра с одинаковым чётным номером
    @ParameterizedTest(name = "{0}")
    @MethodSource("strategies")
    void keepsBothNotesWithSameEvenNumber(SortStrategy strategy) {
        Note firstEight = note("Банк", 8);
        Note secondEight = note("Аптека", 8);
        Note three = note("Встреча", 3);
        Note two = note("План", 2);
        Note[] notes = {firstEight, three, secondEight, two};

        EvenNumberSorter.sort(notes, strategy);

        assertSame(two, notes[0]);
        assertSame(three, notes[1]);
        assertTrue((notes[2] == firstEight && notes[3] == secondEight)
                || (notes[2] == secondEight && notes[3] == firstEight));
    }

    // не вызывает стратегию, если переставлять нечего
    @Test
    void skipsArraysWithFewerThanTwoEvenNotes() {
        Note five = note("Банк", 5);
        Note three = note("Аптека", 3);
        Note two = note("План", 2);
        Note[] empty = {};
        Note[] oddsOnly = {five, three};
        Note[] oneEven = {five, two, three};
        SortStrategy unexpectedStrategy = (notes, order) -> fail("сортировка здесь не нужна");

        EvenNumberSorter.sort(empty, unexpectedStrategy);
        EvenNumberSorter.sort(oddsOnly, unexpectedStrategy);
        EvenNumberSorter.sort(oneEven, unexpectedStrategy);

        assertArrayEquals(new Note[0], empty);
        assertArrayEquals(new Note[]{five, three}, oddsOnly);
        assertArrayEquals(new Note[]{five, two, three}, oneEven);
    }

    private static Note note(String title, int number) {
        return Note.builder()
                .title(title)
                .number(number)
                .date(DATE)
                .build();
    }
}
