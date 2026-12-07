package xyz.lastcoderslab.jnotes.manager.sort;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import xyz.lastcoderslab.jnotes.entity.NoteList;
import xyz.lastcoderslab.jnotes.entity.Note;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MergeSortStrategyTest {
    private static final Comparator<Note> NATURAL_ORDER = Comparator.naturalOrder();
    private static final LocalDateTime BASE_DATE = LocalDateTime.of(2026, 11, 1, 9, 0);

    private final SortStrategy strategy = new MergeSortStrategy();

    // обрабатывает пустой список
    @Test
    void sortsEmptyList() {
        NoteList notes = NoteList.withSize(0);

        strategy.sort(notes, NATURAL_ORDER);

        assertTrue(notes.isEmpty());
    }

    // оставляет единственную заметку на месте
    @Test
    void preservesSingleNote() {
        Note only = note("Банк", 2, 0);
        NoteList notes = NoteList.wrap(new Note[]{only});

        strategy.sort(notes, NATURAL_ORDER);

        assertSame(only, notes.get(0));
    }

    // проверяет прямой и обратный порядок
    @ParameterizedTest(name = "Обратный порядок на входе: {0}")
    @ValueSource(booleans = {false, true})
    void handlesOrderedAndReversedLists(boolean reversed) {
        Note first = note("Аптека", 9, 4);
        Note second = note("Банк", 2, 0);
        Note third = note("Встреча", 4, 0);
        List<Note> expected = List.of(first, second, third);
        NoteList notes = NoteList.generate(expected.size(),
                index -> expected.get(reversed ? expected.size() - 1 - index : index));

        strategy.sort(notes, NATURAL_ORDER);

        assertEquals(expected, notes);
    }

    // сравнивает все три поля по приоритету
    @Test
    void sortsByTitleThenNumberThenDate() {
        Note pharmacy = note("Аптека", 9, 4);
        Note bankEarly = note("Банк", 2, 0);
        Note bankLate = note("Банк", 2, 1);
        Note bankHighNumber = note("Банк", 8, 0);
        NoteList notes = NoteList.wrap(new Note[]{bankLate, bankHighNumber, pharmacy, bankEarly});

        strategy.sort(notes, NATURAL_ORDER);

        assertEquals(List.of(pharmacy, bankEarly, bankLate, bankHighNumber), notes);
    }

    // проверяет сортировку только по номеру
    @Test
    void sortsUsingProvidedComparator() {
        Note pharmacy = note("Аптека", 8, 0);
        Note bank = note("Банк", 2, 0);
        Note meeting = note("Встреча", 4, 0);
        NoteList notes = NoteList.wrap(new Note[]{pharmacy, bank, meeting});

        strategy.sort(notes, Comparator.comparingInt(Note::getNumber));

        assertEquals(List.of(bank, meeting, pharmacy), notes);
    }

    // сохраняет все экземпляры при равных ключах
    @ParameterizedTest(name = "Число разных ключей: {0}")
    @ValueSource(ints = {8, 1})
    void preservesAllNotesWhenKeysRepeat(int distinctKeys) {
        NoteList notes = NoteList.generate(4096, index -> note("Банк", index % distinctKeys, 0));
        Map<Note, Boolean> remaining = new IdentityHashMap<>();
        for (Note note : notes) {
            remaining.put(note, true);
        }

        strategy.sort(notes, NATURAL_ORDER);

        for (int index = 0; index < notes.size(); index++) {
            assertNotNull(remaining.remove(notes.get(index)), "Лишний или повторный экземпляр на индексе " + index);
            if (index > 0) {
                assertTrue(NATURAL_ORDER.compare(notes.get(index - 1), notes.get(index)) <= 0,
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
        NoteList notes = NoteList.wrap(new Note[]{firstBank, meeting, pharmacy, secondBank});

        strategy.sort(notes, NATURAL_ORDER);

        assertSame(pharmacy, notes.get(0));
        assertSame(firstBank, notes.get(1));
        assertSame(secondBank, notes.get(2));
        assertSame(meeting, notes.get(3));
    }

    private static Note note(String title, int number, int daysLater) {
        return Note.builder()
                .title(title)
                .number(number)
                .date(BASE_DATE.plusDays(daysLater))
                .build();
    }
}
