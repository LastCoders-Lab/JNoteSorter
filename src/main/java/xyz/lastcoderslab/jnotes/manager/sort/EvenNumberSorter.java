package xyz.lastcoderslab.jnotes.manager.sort;

import xyz.lastcoderslab.jnotes.entity.NoteList;
import xyz.lastcoderslab.jnotes.entity.Note;

import java.util.Comparator;
import java.util.List;

public final class EvenNumberSorter {
    private static final Comparator<Note> BY_NUMBER = Comparator.comparingInt(Note::getNumber);

    private EvenNumberSorter() {
    }

    public static void sort(Note[] notes, SortStrategy strategy) {
        sort(NoteList.wrap(notes), strategy);
    }

    public static void sort(List<Note> notes, SortStrategy strategy) {
        sort(notes, strategy, BY_NUMBER);
    }

    public static void sort(List<Note> notes, SortStrategy strategy, Comparator<Note> order) {
        int size = notes.size();
        int evenCount = 0;
        for (int index = 0; index < size; index++) {
            if (isEven(notes.get(index))) {
                evenCount++;
            }
        }

        if (evenCount < 2) {
            return;
        }

        NoteList evenNotes = NoteList.withSize(evenCount);
        int position = 0;
        for (int index = 0; index < size; index++) {
            Note note = notes.get(index);
            if (isEven(note)) {
                evenNotes.set(position++, note);
            }
        }

        strategy.sort(evenNotes, order);

        position = 0;
        for (int index = 0; index < size; index++) {
            if (isEven(notes.get(index))) {
                notes.set(index, evenNotes.get(position++));
            }
        }
    }

    private static boolean isEven(Note note) {
        return note.getNumber() % 2 == 0;
    }
}
