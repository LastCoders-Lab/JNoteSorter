package xyz.lastcoderslab.jnotes.collection;

import org.junit.jupiter.api.Test;
import xyz.lastcoderslab.jnotes.entity.Note;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class NoteListTest {
    @Test
    void fillsEachIndexOnceInEncounterOrder() {
        List<Integer> reads = new ArrayList<>();
        List<Note> notes = NoteList.generate(3, index -> {
            reads.add(index);
            return note(10 - index);
        });

        assertEquals(List.of(0, 1, 2), reads);
        assertEquals(List.of(10, 9, 8), notes.stream().map(Note::getNumber).toList());
    }

    @Test
    void skipsTheSourceForAnEmptyList() {
        NoteList notes = NoteList.generate(0, index -> fail("пустой список запросил элемент"));

        assertTrue(notes.isEmpty());
        assertThrows(IndexOutOfBoundsException.class, () -> notes.get(0));
    }

    @Test
    void sharesChangesBetweenTheListAndItsBackingArray() {
        Note first = note(1);
        Note second = note(2);
        Note[] array = {first, second};
        NoteList notes = NoteList.wrap(array);

        assertSame(array, notes.backingArray());
        assertSame(first, notes.set(0, second));
        assertSame(second, array[0]);
        array[1] = first;
        assertSame(first, notes.get(1));
    }

    @Test
    void copyKeepsTheSameNotesInIndependentStorage() {
        Note first = note(1);
        Note second = note(2);
        NoteList original = NoteList.wrap(new Note[]{first, second});
        NoteList copy = original.copy();

        assertSame(first, copy.get(0));
        assertSame(second, copy.get(1));

        copy.set(0, second);
        copy.set(1, first);

        assertEquals(List.of(second, first), copy);
        assertEquals(List.of(first, second), original);
    }

    @Test
    void rejectsResizingAndBuiltInSort() {
        List<Note> notes = NoteList.generate(2, index -> note(2 - index));

        assertThrows(UnsupportedOperationException.class, () -> notes.add(note(3)));
        assertThrows(UnsupportedOperationException.class, () -> notes.remove(0));
        assertThrows(UnsupportedOperationException.class, () -> notes.removeIf(note -> true));
        assertThrows(UnsupportedOperationException.class, notes::clear);
        assertThrows(UnsupportedOperationException.class, () -> notes.replaceAll(existing -> note(1)));
        assertThrows(UnsupportedOperationException.class, () -> notes.sort(Comparator.naturalOrder()));
        assertEquals(List.of(note(2), note(1)), notes);
    }

    @Test
    void iteratesInIndexOrderAndComparesByContents() {
        List<Note> notes = NoteList.generate(2, NoteListTest::note);
        List<Note> expected = List.of(note(0), note(1));
        Iterator<Note> iterator = notes.iterator();

        assertEquals(2, notes.size());
        assertSame(notes.get(0), iterator.next());
        assertThrows(UnsupportedOperationException.class, iterator::remove);
        assertSame(notes.get(1), iterator.next());
        assertFalse(iterator.hasNext());
        assertThrows(NoSuchElementException.class, iterator::next);
        assertEquals(expected, notes);
        assertEquals(notes, expected);
        assertEquals(expected.hashCode(), notes.hashCode());
    }

    @Test
    void rejectsUnsupportedQueriesAndViews() {
        List<Note> notes = NoteList.generate(1, NoteListTest::note);

        assertThrows(UnsupportedOperationException.class, () -> notes.contains(note(0)));
        assertThrows(UnsupportedOperationException.class, () -> notes.indexOf(note(0)));
        assertThrows(UnsupportedOperationException.class, notes::toArray);
        assertThrows(UnsupportedOperationException.class, notes::listIterator);
        assertThrows(UnsupportedOperationException.class, () -> notes.subList(0, 1));
        assertThrows(UnsupportedOperationException.class, notes::reversed);
    }

    private static Note note(int number) {
        return Note.builder().title("План").number(number)
                .date(LocalDateTime.of(2026, 12, 4, 10, 0)).build();
    }
}
