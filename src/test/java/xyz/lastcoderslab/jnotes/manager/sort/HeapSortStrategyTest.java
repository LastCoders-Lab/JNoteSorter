package xyz.lastcoderslab.jnotes.manager.sort;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import xyz.lastcoderslab.jnotes.entity.NoteList;
import xyz.lastcoderslab.jnotes.entity.Note;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HeapSortStrategyTest {
    private static final Comparator<Note> NATURAL_ORDER = Comparator.naturalOrder();
    private static final LocalDateTime BASE_DATE = LocalDateTime.of(2026, 11, 1, 9, 0);

    private final SortStrategy strategy = new HeapSortStrategy();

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
        Note first = note("Банк", 1, 0);
        Note second = note("Банк", 2, 0);
        Note third = note("Банк", 3, 0);
        Note fourth = note("Банк", 4, 0);
        List<Note> expected = List.of(first, second, third, fourth);
        NoteList notes = NoteList.generate(expected.size(),
                index -> expected.get(reversed ? expected.size() - 1 - index : index));

        strategy.sort(notes, NATURAL_ORDER);

        assertEquals(expected, notes);
    }

    // проверяет приоритет названия, номера и даты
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

    // проверяет отдельный компаратор по номеру
    @Test
    void sortsUsingProvidedComparator() {
        Note pharmacy = note("Аптека", 8, 0);
        Note bank = note("Банк", 2, 0);
        Note meeting = note("Встреча", 4, 0);
        NoteList notes = NoteList.wrap(new Note[]{bank, pharmacy, meeting});

        strategy.sort(notes, Comparator.comparingInt(Note::getNumber).reversed());

        assertEquals(List.of(pharmacy, meeting, bank), notes);
    }

    // проверяет порядок и сохранение экземпляров при равных ключах
    @ParameterizedTest(name = "Число разных ключей: {0}")
    @ValueSource(ints = {8, 1})
    void preservesAllNotesWhenKeysRepeat(int distinctKeys) {
        NoteList notes = NoteList.generate(4096, index -> note("Банк", index % distinctKeys, 0));
        Set<Note> remaining = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Note note : notes) {
            remaining.add(note);
        }

        strategy.sort(notes, NATURAL_ORDER);

        for (int index = 0; index < notes.size(); index++) {
            assertTrue(remaining.remove(notes.get(index)), "Лишний или повторный экземпляр на индексе " + index);
            if (index > 0) {
                assertTrue(NATURAL_ORDER.compare(notes.get(index - 1), notes.get(index)) <= 0,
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
