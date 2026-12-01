package xyz.lastcoderslab.jnotes.sort;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import xyz.lastcoderslab.jnotes.entity.Note;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HeapSortStrategyTest {
    private static final Comparator<Note> NATURAL_ORDER = Comparator.naturalOrder();
    private static final LocalDateTime BASE_DATE = LocalDateTime.of(2026, 11, 1, 9, 0);

    private final SortStrategy strategy = new HeapSortStrategy();

    // проверяет пустой массив
    @Test
    void sortsEmptyArray() {
        Note[] notes = {};

        strategy.sort(notes, NATURAL_ORDER);

        assertArrayEquals(new Note[0], notes);
    }

    // оставляет единственную заметку на месте
    @Test
    void preservesSingleNote() {
        Note only = note("Банк", 2, 0);
        Note[] notes = {only};

        strategy.sort(notes, NATURAL_ORDER);

        assertSame(only, notes[0]);
    }

    // проверяет прямой и обратный порядок
    @ParameterizedTest(name = "Обратный порядок на входе: {0}")
    @ValueSource(booleans = {false, true})
    void handlesOrderedAndReversedArrays(boolean reversed) {
        Note first = note("Банк", 1, 0);
        Note second = note("Банк", 2, 0);
        Note third = note("Банк", 3, 0);
        Note fourth = note("Банк", 4, 0);
        Note[] expected = {first, second, third, fourth};
        Note[] notes = reversed ? new Note[]{fourth, third, second, first} : expected.clone();

        strategy.sort(notes, NATURAL_ORDER);

        assertArrayEquals(expected, notes);
    }

    // проверяет приоритет названия, номера и даты
    @Test
    void sortsByTitleThenNumberThenDate() {
        Note pharmacy = note("Аптека", 9, 4);
        Note bankEarly = note("Банк", 2, 0);
        Note bankLate = note("Банк", 2, 1);
        Note bankHighNumber = note("Банк", 8, 0);
        Note[] notes = {bankLate, bankHighNumber, pharmacy, bankEarly};

        strategy.sort(notes, NATURAL_ORDER);

        assertArrayEquals(new Note[]{pharmacy, bankEarly, bankLate, bankHighNumber}, notes);
    }

    // проверяет отдельный компаратор по номеру
    @Test
    void sortsUsingProvidedComparator() {
        Note pharmacy = note("Аптека", 8, 0);
        Note bank = note("Банк", 2, 0);
        Note meeting = note("Встреча", 4, 0);
        Note[] notes = {bank, pharmacy, meeting};

        strategy.sort(notes, Comparator.comparingInt(Note::getNumber).reversed());

        assertArrayEquals(new Note[]{pharmacy, meeting, bank}, notes);
    }

    // проверяет порядок и сохранение экземпляров при равных ключах
    @ParameterizedTest(name = "Число разных ключей: {0}")
    @ValueSource(ints = {8, 1})
    void preservesAllNotesWhenKeysRepeat(int distinctKeys) {
        Note[] notes = new Note[4096];
        Set<Note> remaining = Collections.newSetFromMap(new IdentityHashMap<>());
        for (int index = 0; index < notes.length; index++) {
            notes[index] = note("Банк", index % distinctKeys, 0);
            remaining.add(notes[index]);
        }

        strategy.sort(notes, NATURAL_ORDER);

        for (int index = 0; index < notes.length; index++) {
            assertTrue(remaining.remove(notes[index]), "Лишний или повторный экземпляр на индексе " + index);
            if (index > 0) {
                assertTrue(NATURAL_ORDER.compare(notes[index - 1], notes[index]) <= 0,
                        "Нарушен порядок на индексе " + index);
            }
        }
        assertTrue(remaining.isEmpty(), "Часть исходных заметок потеряна");
    }

    private static Note note(String title, int number, int daysLater) {
        return Note.builder()
                .title(title)
                .number(number)
                .date(BASE_DATE.plusDays(daysLater))
                .build();
    }
}
