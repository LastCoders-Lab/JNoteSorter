package xyz.lastcoderslab.jnotes.sort;

import xyz.lastcoderslab.jnotes.entity.Note;

import java.util.Comparator;

public final class HeapSortStrategy implements SortStrategy {
    @Override
    public void sort(Note[] notes, Comparator<Note> order) {

        for (int root = notes.length / 2 - 1; root >= 0; root--) {
            siftDown(notes, root, notes.length, order);
        }


        for (int end = notes.length - 1; end > 0; end--) {
            Note maximum = notes[0];
            notes[0] = notes[end];
            notes[end] = maximum;

            siftDown(notes, 0, end, order);
        }
    }

    private void siftDown(Note[] notes, int root, int size, Comparator<Note> order) {
        Note value = notes[root];

        while (root < size / 2) {
            int child = 2 * root + 1;
            int rightChild = child + 1;

            if (rightChild < size && order.compare(notes[rightChild], notes[child]) > 0) {
                child = rightChild;
            }

            if (order.compare(value, notes[child]) >= 0) {
                break;
            }

            notes[root] = notes[child];
            root = child;
        }

        notes[root] = value;
    }
}
