package xyz.lastcoderslab.jnotes.sort;

import xyz.lastcoderslab.jnotes.entity.Note;

import java.util.Comparator;

public final class EvenNumberSorter {
    private static final Comparator<Note> BY_NUMBER = Comparator.comparingInt(Note::getNumber);

    private EvenNumberSorter() {
    }

    public static void sort(Note[] notes, SortStrategy strategy) {
        int evenCount = 0;
        for (Note note : notes) {
            if (isEven(note)) {
                evenCount++;
            }
        }

        if (evenCount < 2) {
            return;
        }

        Note[] evenNotes = new Note[evenCount];
        int position = 0;
        for (Note note : notes) {
            if (isEven(note)) {
                evenNotes[position++] = note;
            }
        }

        strategy.sort(evenNotes, BY_NUMBER);


        position = 0;
        for (int index = 0; index < notes.length; index++) {
            if (isEven(notes[index])) {
                notes[index] = evenNotes[position++];
            }
        }
    }

    private static boolean isEven(Note note) {
        return note.getNumber() % 2 == 0;
    }
}
