package xyz.lastcoderslab.jnotes.count;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import xyz.lastcoderslab.jnotes.collection.NoteList;
import xyz.lastcoderslab.jnotes.entity.Note;

import java.time.LocalDateTime;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NoteCounterTest {
    private static final LocalDateTime DATE = LocalDateTime.of(2026, 12, 3, 10, 0);

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsNonPositiveWorkerCounts(int parallelism) {
        assertThrows(IllegalArgumentException.class, () -> new NoteCounter(parallelism));
    }

    @Test
    void requiresASampleEvenWhenTheListIsEmpty() {
        NoteCounter counter = new NoteCounter(1);
        assertThrows(NullPointerException.class, () -> counter.count(NoteList.withSize(0), null));
    }

    // считает совпадения на границах участков и сохраняет порядок списка
    @ParameterizedTest(name = "Число потоков: {0}")
    @ValueSource(ints = {2, 3, 20})
    void countsDuplicatesAcrossRanges(int parallelism) throws InterruptedException, ExecutionException {
        Note sample = note("План", 7, DATE);
        Note differentTitle = note("Отчёт", 7, DATE);
        Note differentNumber = note("План", 8, DATE);
        Note differentDate = note("План", 7, DATE.plusNanos(1));
        NoteList notes = NoteList.wrap(new Note[]{
                sample, differentTitle, differentNumber, note("План", 7, DATE),
                note("План", 7, DATE), differentDate, differentTitle, note("План", 7, DATE),
                differentNumber, note("План", 7, DATE)
        });
        NoteList before = notes.copy();

        assertEquals(5, new NoteCounter(parallelism).count(notes, sample));
        for (int index = 0; index < notes.size(); index++) {
            assertSame(before.get(index), notes.get(index));
        }
    }

    // отдельные экземпляры с одинаковыми полями равны
    @Test
    void givesEqualNotesTheSameHashCode() {
        Note first = note("Банк", 42, DATE);
        Note second = note("Банк", 42, DATE);

        assertNotSame(first, second);
        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    // совпадение хешей само по себе не считается вхождением
    @Test
    void ignoresHashCollisions() throws InterruptedException, ExecutionException {
        Note sample = note("Aa", 42, DATE);
        Note other = note("BB", 42, DATE);

        assertEquals(sample.hashCode(), other.hashCode());
        assertNotEquals(sample, other);
        NoteList notes = NoteList.wrap(new Note[]{sample, other});
        assertEquals(1, new NoteCounter(2).count(notes, sample));
    }

    // возвращает ноль, если образца нет в списке
    @Test
    void returnsZeroWhenNoteIsAbsent() throws InterruptedException, ExecutionException {
        Note sample = note("План", 7, DATE);
        NoteList notes = NoteList.wrap(new Note[]{note("План", 8, DATE), note("План", 7, DATE.plusDays(1))});

        assertEquals(0, new NoteCounter(2).count(notes, sample));
    }

    // проверяет списки из нуля и одной заметки
    @Test
    void handlesEmptyAndSingletonLists() throws InterruptedException, ExecutionException {
        Note sample = note("План", 7, DATE);
        NoteCounter counter = new NoteCounter(3);

        assertEquals(0, counter.count(NoteList.withSize(0), sample));
        assertEquals(1, counter.count(NoteList.generate(1, index -> note("План", 7, DATE)), sample));
    }

    private static Note note(String title, int number, LocalDateTime date) {
        return Note.builder()
                .title(title)
                .number(number)
                .date(date)
                .build();
    }
}
