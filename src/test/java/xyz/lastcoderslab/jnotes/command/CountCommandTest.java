package xyz.lastcoderslab.jnotes.command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import xyz.lastcoderslab.jnotes.ConsoleTestSupport;
import xyz.lastcoderslab.jnotes.entity.Note;

import java.util.List;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CountCommandTest extends ConsoleTestSupport {
    private final CountCommand command = new CountCommand(dataManager);

    @Test
    void restoresTheInterruptFlagWhenCountingIsInterrupted() {
        dataManager.setData(new Note[]{note("План", 2)});
        CountCommand interrupted = new CountCommand(dataManager, (notes, sample) -> {
            throw new InterruptedException();
        });

        try {
            interrupted.execute(new String[]{"0"});

            assertTrue(Thread.currentThread().isInterrupted());
            assertTrue(output().contains("Подсчёт прерван"));
        } finally {
            Thread.interrupted();
        }
    }

    @Test
    void reportsWorkerFailureWithoutPrintingACount() {
        dataManager.setData(new Note[]{note("План", 2)});
        CountCommand failing = new CountCommand(dataManager, (notes, sample) -> {
            throw new ExecutionException(new IllegalStateException("ошибка в потоке"));
        });

        failing.execute(new String[]{"0"});

        assertTrue(output().contains("Не удалось подсчитать вхождения"));
        assertFalse(output().contains("Вхождений заметки"));
    }

    // индекс выбирает образец, совпадение проверяется по полям заметки
    @ParameterizedTest
    @CsvSource({"0, 1", "2, 2"})
    void countsOccurrencesOfTheNoteAtTheGivenIndex(int index, int expectedCount) {
        Note[] notes = {note("Отчёт", 17), note("План", 17), note("План", 17)};
        dataManager.setData(notes.clone());
        input("n\n");

        command.execute(new String[]{Integer.toString(index)});

        assertEquals(List.of(
                "Целевая заметка [" + index + "]: " + notes[index],
                "Вхождений заметки [" + index + "]: " + expectedCount,
                "Сохранить список повторяющихся записей? (y/n): ",
                "Сохранение отменено."
        ), output().lines().toList());
        assertArrayEquals(notes, dataManager.getData());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "0 1"})
    void showsUsageWhenArgumentCountIsWrong(String arguments) {
        command.execute(arguments.isEmpty() ? new String[0] : arguments.split(" "));

        assertTrue(output().contains("Формат команды: /count [индекс]"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void reportsWhenThereIsNothingToCount(Note[] notes) {
        dataManager.setData(notes);

        command.execute(new String[]{"0"});

        assertTrue(output().contains("Нет заметок для подсчёта"));
        assertSame(notes, dataManager.getData());
    }

    @ParameterizedTest
    @CsvSource({
            "abc, Индекс должен быть целым числом",
            "2147483648, Индекс должен быть целым числом",
            "-1, Допустимый индекс: от 0 до 1",
            "2, Допустимый индекс: от 0 до 1"
    })
    void reportsInvalidIndex(String index, String expectedMessage) {
        Note[] notes = {note("План", 2), note("Отчёт", 6)};
        dataManager.setData(notes.clone());

        command.execute(new String[]{index});

        assertTrue(output().contains(expectedMessage));
        assertArrayEquals(notes, dataManager.getData());
    }
}
