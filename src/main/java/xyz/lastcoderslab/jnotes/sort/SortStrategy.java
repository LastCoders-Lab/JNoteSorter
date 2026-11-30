package xyz.lastcoderslab.jnotes.sort;

import xyz.lastcoderslab.jnotes.entity.Note;

import java.util.Comparator;

public interface SortStrategy {
    void sort(Note[] notes, Comparator<Note> order);
}
