package xyz.lastcoderslab.jnotes.command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import xyz.lastcoderslab.jnotes.ConsoleTestSupport;
import xyz.lastcoderslab.jnotes.entity.NoteList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GenerateCommandTest extends ConsoleTestSupport {
    private final GenerateCommand command = new GenerateCommand(dataManager);

    @Test
    void generatesANewListOnEachCallAndPrintsItsContents() {
        command.execute(new String[]{"2"});
        NoteList first = dataManager.getNotes();
        assertEquals(2, first.size());
        assertTrue(output().contains("[1] " + first.get(1)));

        command.execute(new String[]{"1"});
        NoteList second = dataManager.getNotes();
        assertEquals(1, second.size());
        assertNotSame(first, second);
        assertNotNull(second.get(0).getNumber());
        assertTrue(output().contains("[0] " + second.get(0)));
    }

    @Test
    void reportsMissingSizeAndKeepsTheCurrentList() {
        NoteList previous = storeNote();

        command.execute(new String[0]);

        assertSame(previous, dataManager.getNotes());
        assertTrue(output().contains("Не хватает аргументов"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-1", "1.5", "abc"})
    void rejectsInvalidSizesAndKeepsTheCurrentList(String size) {
        NoteList previous = storeNote();

        command.execute(new String[]{size});

        assertSame(previous, dataManager.getNotes());
        assertTrue(output().contains("Значение аргумента должно быть целым положительным числом"));
    }

    private NoteList storeNote() {
        dataManager.fillNotes(1, index -> note("План", index));
        return dataManager.getNotes();
    }
}
