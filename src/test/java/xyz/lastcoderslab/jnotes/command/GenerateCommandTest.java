package xyz.lastcoderslab.jnotes.command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import xyz.lastcoderslab.jnotes.ConsoleTestSupport;
import xyz.lastcoderslab.jnotes.entity.Note;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GenerateCommandTest extends ConsoleTestSupport {
    private final GenerateCommand command = new GenerateCommand(dataManager);

    @Test
    void generatesANewArrayOnEachCallAndPrintsItsContents() {
        command.execute(new String[]{"2"});
        Note[] first = dataManager.getData();
        assertEquals(2, first.length);
        assertTrue(output().contains("[1] " + first[1]));

        command.execute(new String[]{"1"});
        Note[] second = dataManager.getData();
        assertEquals(1, second.length);
        assertNotSame(first, second);
        assertEquals(0, second[0].getNumber());
        assertTrue(output().contains("[0] " + second[0]));
    }

    @Test
    void reportsMissingSizeAndKeepsTheCurrentArray() {
        Note[] previous = new Note[0];
        dataManager.setData(previous);

        command.execute(new String[0]);

        assertSame(previous, dataManager.getData());
        assertTrue(output().contains("Не хватает аргументов"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-1", "1.5", "abc"})
    void rejectsInvalidSizesAndKeepsTheCurrentArray(String size) {
        Note[] previous = new Note[0];
        dataManager.setData(previous);

        command.execute(new String[]{size});

        assertSame(previous, dataManager.getData());
        assertTrue(output().contains("Значение аргумента должно быть целым положительным числом"));
    }
}
