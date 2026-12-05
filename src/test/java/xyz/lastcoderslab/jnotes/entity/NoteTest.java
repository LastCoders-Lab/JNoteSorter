package xyz.lastcoderslab.jnotes.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NoteTest {
    @Test
    void builtNoteKeepsItsValuesWhenBuilderIsReused() {
        LocalDateTime date = LocalDateTime.of(2026, 12, 3, 10, 0);
        Note.Builder builder = Note.builder().title("План").number(7).date(date);
        Note first = builder.build();
        Note copy = builder.build();
        Note next = builder.title("Отчёт").number(8).date(date.plusDays(1)).build();

        assertEquals("План", first.getTitle());
        assertEquals(7, first.getNumber());
        assertEquals(date, first.getDate());
        assertEquals("Отчёт", next.getTitle());
        assertNotSame(first, copy);
        assertEquals(first, copy);
        assertEquals(0, first.compareTo(copy));
        assertEquals(first.hashCode(), copy.hashCode());
    }

    @Test
    void equalsAcceptsItselfAndRejectsNullAndOtherTypes() {
        Note note = Note.builder().title("План").number(7).date(LocalDateTime.of(2026, 12, 3, 10, 0)).build();

        assertTrue(note.equals(note));
        assertFalse(note.equals(null));
        assertFalse(note.equals("План"));
    }
}
