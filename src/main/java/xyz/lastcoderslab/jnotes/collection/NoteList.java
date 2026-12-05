package xyz.lastcoderslab.jnotes.collection;

import xyz.lastcoderslab.jnotes.entity.Note;

import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.RandomAccess;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class NoteList implements List<Note>, RandomAccess {
    private final Note[] elements;

    private NoteList(Note[] elements) {
        this.elements = Objects.requireNonNull(elements);
    }

    public static NoteList wrap(Note[] elements) {
        return new NoteList(elements);
    }

    public static NoteList withSize(int size) {
        return new NoteList(new Note[size]);
    }

    public static NoteList generate(int size, IntFunction<Note> noteAt) {
        Objects.requireNonNull(noteAt);
        NoteList notes = withSize(size);
        IntStream.range(0, size).forEachOrdered(index -> notes.set(index, noteAt.apply(index)));
        return notes;
    }

    public NoteList copy() {
        return new NoteList(elements.clone());
    }

    public Note[] backingArray() {
        return elements;
    }

    @Override
    public int size() {
        return elements.length;
    }

    @Override
    public boolean isEmpty() {
        return elements.length == 0;
    }

    @Override
    public Iterator<Note> iterator() {
        return Arrays.stream(elements).iterator();
    }

    @Override
    public Note get(int index) {
        return elements[index];
    }

    @Override
    public Note set(int index, Note note) {
        Note previous = elements[index];
        elements[index] = note;
        return previous;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof List<?> list) || size() != list.size()) {
            return false;
        }
        Iterator<?> iterator = list.iterator();
        for (Note note : elements) {
            if (!Objects.equals(note, iterator.next())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(elements);
    }

    private static UnsupportedOperationException unsupported() {
        return new UnsupportedOperationException("NoteList не поддерживает эту операцию");
    }

    @Override
    public boolean contains(Object value) {
        throw unsupported();
    }

    @Override
    public boolean containsAll(Collection<?> values) {
        throw unsupported();
    }

    @Override
    public int indexOf(Object value) {
        throw unsupported();
    }

    @Override
    public int lastIndexOf(Object value) {
        throw unsupported();
    }

    @Override
    public Object[] toArray() {
        throw unsupported();
    }

    @Override
    public <T> T[] toArray(T[] destination) {
        throw unsupported();
    }

    @Override
    public <T> T[] toArray(IntFunction<T[]> generator) {
        throw unsupported();
    }

    @Override
    public ListIterator<Note> listIterator() {
        throw unsupported();
    }

    @Override
    public ListIterator<Note> listIterator(int index) {
        throw unsupported();
    }

    @Override
    public List<Note> subList(int fromIndex, int toIndex) {
        throw unsupported();
    }

    @Override
    public List<Note> reversed() {
        throw unsupported();
    }

    @Override
    public Note getFirst() {
        throw unsupported();
    }

    @Override
    public Note getLast() {
        throw unsupported();
    }

    @Override
    public Stream<Note> parallelStream() {
        throw unsupported();
    }

    @Override
    public void forEach(Consumer<? super Note> action) {
        throw unsupported();
    }

    @Override
    public boolean add(Note note) {
        throw unsupported();
    }

    @Override
    public void add(int index, Note note) {
        throw unsupported();
    }

    @Override
    public boolean addAll(Collection<? extends Note> notes) {
        throw unsupported();
    }

    @Override
    public boolean addAll(int index, Collection<? extends Note> notes) {
        throw unsupported();
    }

    @Override
    public Note remove(int index) {
        throw unsupported();
    }

    @Override
    public boolean remove(Object value) {
        throw unsupported();
    }

    @Override
    public Note removeFirst() {
        throw unsupported();
    }

    @Override
    public Note removeLast() {
        throw unsupported();
    }

    @Override
    public boolean removeAll(Collection<?> values) {
        throw unsupported();
    }

    @Override
    public boolean retainAll(Collection<?> values) {
        throw unsupported();
    }

    @Override
    public boolean removeIf(Predicate<? super Note> filter) {
        throw unsupported();
    }

    @Override
    public void clear() {
        throw unsupported();
    }

    @Override
    public void replaceAll(UnaryOperator<Note> operator) {
        throw unsupported();
    }

    @Override
    public void sort(Comparator<? super Note> comparator) {
        throw new UnsupportedOperationException("Для сортировки заметок используйте SortStrategy");
    }
}
