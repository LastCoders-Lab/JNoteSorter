package xyz.lastcoderslab.jnotes.manager.sort;

import xyz.lastcoderslab.jnotes.entity.Note;

import java.util.Comparator;
import java.util.List;

public final class HeapSortStrategy implements SortStrategy {
    @Override
    public void sort(List<Note> notes, Comparator<Note> order) {

        int size = notes.size();
        for (int root = size / 2 - 1; root >= 0; root--) {
            siftDown(notes, root, size, order);
        }


        for (int end = size - 1; end > 0; end--) {
            Note maximum = notes.get(0);
            notes.set(0, notes.get(end));
            notes.set(end, maximum);

            siftDown(notes, 0, end, order);
        }
    }

    private void siftDown(List<Note> notes, int root, int size, Comparator<Note> order) {
        Note value = notes.get(root);

        while (root < size / 2) {
            int child = 2 * root + 1;
            int rightChild = child + 1;

            if (rightChild < size && order.compare(notes.get(rightChild), notes.get(child)) > 0) {
                child = rightChild;
            }

            if (order.compare(value, notes.get(child)) >= 0) {
                break;
            }

            notes.set(root, notes.get(child));
            root = child;
        }

        notes.set(root, value);
    }
}
