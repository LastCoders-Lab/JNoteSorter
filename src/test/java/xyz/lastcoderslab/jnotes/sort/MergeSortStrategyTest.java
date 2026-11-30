package xyz.lastcoderslab.jnotes.sort;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import xyz.lastcoderslab.jnotes.entity.Note;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MergeSortStrategyTest {
    private static final Comparator<Note> NATURAL_ORDER = Comparator.naturalOrder();
    private static final LocalDateTime BASE_DATE = LocalDateTime.of(2026, 11, 1, 9, 0);

    private final SortStrategy strategy = new MergeSortStrategy();

    // корректно обрабатывает пустой массив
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
        Note first = note("Аптека", 9, 4);
        Note second = note("Банк", 2, 0);
        Note third = note("Встреча", 4, 0);
        Note[] notes = reversed ? new Note[]{third, second, first} : new Note[]{first, second, third};

        strategy.sort(notes, NATURAL_ORDER);

        assertArrayEquals(new Note[]{first, second, third}, notes);
    }

    // сравнивает все три поля по приоритету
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

    // проверяет сортировку только по номеру
    @Test
    void sortsUsingProvidedComparator() {
        Note pharmacy = note("Аптека", 8, 0);
        Note bank = note("Банк", 2, 0);
        Note meeting = note("Встреча", 4, 0);
        Note[] notes = {pharmacy, bank, meeting};

        strategy.sort(notes, Comparator.comparingInt(Note::getNumber));

        assertArrayEquals(new Note[]{bank, meeting, pharmacy}, notes);
    }

    // сохраняет все экземпляры при равных ключах
    @ParameterizedTest(name = "Число разных ключей: {0}")
    @ValueSource(ints = {8, 1})
    void preservesAllNotesWhenKeysRepeat(int distinctKeys) {
        Note[] notes = new Note[4096];
        Map<Note, Boolean> remaining = new IdentityHashMap<>();
        for (int index = 0; index < notes.length; index++) {
            notes[index] = note("Банк", index % distinctKeys, 0);
            remaining.put(notes[index], true);
        }

        strategy.sort(notes, NATURAL_ORDER);

        for (int index = 0; index < notes.length; index++) {
            assertNotNull(remaining.remove(notes[index]), "Лишний или повторный экземпляр на индексе " + index);
            if (index > 0) {
                assertTrue(NATURAL_ORDER.compare(notes[index - 1], notes[index]) <= 0,
                        "Нарушен порядок на индексе " + index);
            }
        }
        assertTrue(remaining.isEmpty(), "Часть исходных заметок потеряна");
    }

    // сохраняет порядок двух равных заметок
    @Test
    void preservesRelativeOrderOfEqualNotes() {
        Note firstBank = note("Банк", 2, 0);
        Note secondBank = note("Банк", 2, 0);
        Note pharmacy = note("Аптека", 1, 0);
        Note meeting = note("Встреча", 1, 0);
        Note[] notes = {firstBank, meeting, pharmacy, secondBank};

        strategy.sort(notes, NATURAL_ORDER);

        assertSame(pharmacy, notes[0]);
        assertSame(firstBank, notes[1]);
        assertSame(secondBank, notes[2]);
        assertSame(meeting, notes[3]);
    }

    private static Note note(String title, int number, int daysLater) {
        return Note.builder()
                .title(title)
                .number(number)
                .date(BASE_DATE.plusDays(daysLater))
                .build();
    }
}
