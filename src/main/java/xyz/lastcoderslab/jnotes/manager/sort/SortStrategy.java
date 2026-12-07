package xyz.lastcoderslab.jnotes.manager.sort;

import xyz.lastcoderslab.jnotes.entity.NoteList;
import xyz.lastcoderslab.jnotes.entity.Note;

import java.util.Comparator;
import java.util.List;

@FunctionalInterface
public interface SortStrategy {
    void sort(List<Note> notes, Comparator<Note> order);

    default void sort(Note[] notes, Comparator<Note> order) {
        sort(NoteList.wrap(notes), order);
    }
}
