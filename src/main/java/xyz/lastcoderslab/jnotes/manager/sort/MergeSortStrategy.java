package xyz.lastcoderslab.jnotes.manager.sort;

import xyz.lastcoderslab.jnotes.entity.NoteList;
import xyz.lastcoderslab.jnotes.entity.Note;

import java.util.Comparator;
import java.util.List;

public final class MergeSortStrategy implements SortStrategy {
    @Override
    public void sort(List<Note> notes, Comparator<Note> order) {
        NoteList buffer = null;
        int size = notes.size();
        boolean merged;

        do {
            merged = false;
            int start = 0;

            while (start < size) {
                int middle = findRunEnd(notes, start, order);
                if (middle == size) {
                    break;
                }

                int end = findRunEnd(notes, middle, order);
                if (buffer == null) {
                    buffer = NoteList.withSize(size);
                }

                merge(notes, buffer, start, middle, end, order);
                merged = true;
                start = end;
            }
        } while (merged);
    }

    private int findRunEnd(List<Note> notes, int start, Comparator<Note> order) {
        int end = start + 1;
        while (end < notes.size() && order.compare(notes.get(end - 1), notes.get(end)) <= 0) {
            end++;
        }
        return end;
    }

    private void merge(List<Note> notes, NoteList buffer, int start, int middle, int end,
                       Comparator<Note> order) {
        int left = start;
        int right = middle;
        int destination = start;

        while (left < middle && right < end) {
            if (order.compare(notes.get(left), notes.get(right)) <= 0) {
                buffer.set(destination++, notes.get(left++));
            } else {
                buffer.set(destination++, notes.get(right++));
            }
        }

        while (left < middle) {
            buffer.set(destination++, notes.get(left++));
        }

        while (right < end) {
            buffer.set(destination++, notes.get(right++));
        }

        for (int index = start; index < end; index++) {
            notes.set(index, buffer.get(index));
        }
    }
}
