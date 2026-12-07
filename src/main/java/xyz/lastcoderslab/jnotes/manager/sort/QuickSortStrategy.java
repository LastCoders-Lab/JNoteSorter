package xyz.lastcoderslab.jnotes.manager.sort;

import xyz.lastcoderslab.jnotes.entity.Note;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class QuickSortStrategy implements SortStrategy {
    @Override
    public void sort(List<Note> notes, Comparator<Note> order) {
        sortRange(notes, 0, notes.size(), order);
    }

    private void sortRange(List<Note> notes, int start, int end, Comparator<Note> order) {
        while (end - start > 1) {
            Note pivot = notes.get(ThreadLocalRandom.current().nextInt(start, end));
            int equalStart = start;
            int current = start;
            int greaterStart = end;

            while (current < greaterStart) {
                int comparison = order.compare(notes.get(current), pivot);
                if (comparison < 0) {
                    swap(notes, equalStart, current);
                    equalStart++;
                    current++;
                } else if (comparison > 0) {
                    greaterStart--;
                    swap(notes, current, greaterStart);
                } else {
                    current++;
                }
            }


            if (equalStart - start < end - greaterStart) {
                sortRange(notes, start, equalStart, order);
                start = greaterStart;
            } else {
                sortRange(notes, greaterStart, end, order);
                end = equalStart;
            }
        }
    }

    private void swap(List<Note> notes, int first, int second) {
        Note temporary = notes.get(first);
        notes.set(first, notes.get(second));
        notes.set(second, temporary);
    }
}
