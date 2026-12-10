package xyz.lastcoderslab.jnotes.manager;

import org.junit.jupiter.api.Test;
import xyz.lastcoderslab.jnotes.ConsoleTestSupport;
import xyz.lastcoderslab.jnotes.entity.NoteList;
import xyz.lastcoderslab.jnotes.entity.Note;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataManagerTest extends ConsoleTestSupport {
    @Test
    void generatesCompleteNotesWithRandomNumbersInTheSharedArray() {
        Note[] generated = dataManager.createNotesArray(4);

        assertSame(dataManager, DataManager.getInstance());
        assertSame(generated, DataManager.getInstance().getData());
        assertSame(generated, dataManager.getNotes().backingArray());
        assertEquals(4, generated.length);
        for (Note note : generated) {
            assertNotNull(note.getNumber());
            assertTrue(note.getNumber() >= 0 && note.getNumber() < generated.length);
            assertFalse(note.getTitle().isBlank());
            assertNotNull(note.getDate());
        }
    }

    @Test
    void keepsCurrentListIfFillingFailsPartwayThrough() {
        Note previous = note("План", 1);
        dataManager.fillNotes(1, index -> previous);
        NoteList existing = dataManager.getNotes();

        assertThrows(IllegalArgumentException.class, () -> dataManager.fillNotes(2, index -> {
            if (index == 1) {
                throw new IllegalArgumentException("Некорректная заметка");
            }
            return note("Архив", 2);
        }));

        assertSame(existing, dataManager.getNotes());
        assertSame(previous, existing.get(0));
    }

    @Test
    void printsEmptyCollectionsInBothFormats() {
        for (Note[] empty : new Note[][]{null, new Note[0]}) {
            dataManager.setData(empty);
            assertEquals("Массив пуст", dataManager.dataToPrint());
            assertEquals("", dataManager.dataToPrintFull());
        }
    }

    @Test
    void printsAllTenNotesAtThePreviewLimit() {
        Note[] notes = notes(10);

        assertEquals(indexedLines(notes), DataManager.dataToPrint(notes).lines().toList());
    }

    @Test
    void printsFirstFiveAndLastThreeInPreviewAndAllInFullOutput() {
        Note[] notes = notes(11);
        dataManager.setData(notes);
        List<String> all = indexedLines(notes);
        List<String> preview = new ArrayList<>(all.subList(0, 5));
        preview.add("...");
        preview.addAll(all.subList(8, 11));

        assertEquals(preview, dataManager.dataToPrint().lines().toList());
        assertEquals(all, dataManager.dataToPrintFull().lines().toList());
    }

    private static Note[] notes(int size) {
        Note[] notes = new Note[size];
        for (int i = 0; i < size; i++) {
            notes[i] = note("Test", 100 + i);
        }
        return notes;
    }

    private static List<String> indexedLines(Note[] notes) {
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < notes.length; i++) {
            lines.add("[" + i + "] " + notes[i]);
        }
        return lines;
    }
}
