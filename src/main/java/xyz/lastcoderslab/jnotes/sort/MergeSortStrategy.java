package xyz.lastcoderslab.jnotes.sort;

import xyz.lastcoderslab.jnotes.entity.Note;

import java.util.Comparator;

public final class MergeSortStrategy implements SortStrategy {
    @Override
    public void sort(Note[] notes, Comparator<Note> order) {
        Note[] buffer = null;
        boolean merged;

        do {
            merged = false;
            int start = 0;

            while (start < notes.length) {
                int middle = findRunEnd(notes, start, order);
                if (middle == notes.length) {
                    break;
                }

                int end = findRunEnd(notes, middle, order);
                if (buffer == null) {
                    buffer = new Note[notes.length];
                }

                merge(notes, buffer, start, middle, end, order);
                merged = true;
                start = end;
            }
        } while (merged);
    }

    private int findRunEnd(Note[] notes, int start, Comparator<Note> order) {
        int end = start + 1;
        while (end < notes.length && order.compare(notes[end - 1], notes[end]) <= 0) {
            end++;
        }
        return end;
    }

    private void merge(Note[] notes, Note[] buffer, int start, int middle, int end,
                       Comparator<Note> order) {
        int left = start;
        int right = middle;
        int destination = start;

        while (left < middle && right < end) {
            if (order.compare(notes[left], notes[right]) <= 0) {
                buffer[destination++] = notes[left++];
            } else {
                buffer[destination++] = notes[right++];
            }
        }

        while (left < middle) {
            buffer[destination++] = notes[left++];
        }

        while (right < end) {
            buffer[destination++] = notes[right++];
        }

        System.arraycopy(buffer, start, notes, start, end - start);
    }
}
