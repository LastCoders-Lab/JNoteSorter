package xyz.lastcoderslab.jnotes.command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import xyz.lastcoderslab.jnotes.ConsoleTestSupport;
import xyz.lastcoderslab.jnotes.entity.Note;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ManualInputCommandTest extends ConsoleTestSupport {
    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void usesCurrentDateAndTimeInWholeSecondsForBlankInput(String blankDate) {
        input("1\nПлан\n7\n" + blankDate + "\n");
        LocalDateTime before = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);

        new ManualInputCommand(dataManager).execute(new String[0]);

        LocalDateTime after = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        LocalDateTime saved = dataManager.getData()[0].getDate();
        assertTrue(!saved.isBefore(before) && !saved.isAfter(after), "Сохранённая дата: " + saved);
        assertEquals(0, saved.getNano());
    }

    @ParameterizedTest
    @ValueSource(strings = {"2025-02-29 10:00", "2024-02-30 10:00", "2026-12-03 24:00",
            "2024-02-29 23:59:60", "2024-02-29 23:59:45.123"})
    void asksAgainForAnInvalidDateOrTime(String invalid) {
        input("1\nПлан\n7\n" + invalid + "\n2024-02-29 23:59:45\n");

        new ManualInputCommand(dataManager).execute(new String[0]);

        assertTrue(output().contains("Неверный формат даты"));
        assertEquals(LocalDateTime.of(2024, 2, 29, 23, 59, 45), dataManager.getData()[0].getDate());
    }

    @Test
    void retriesInvalidFieldsAndStoresTheCorrectedNote() {
        input(String.join("\n", "abc", "0", "11", "1",
                "   ", "  Shopping  ", "2.5", " -7 ",
                "tomorrow", "2024-02-29 09:05") + "\n");

        new ManualInputCommand(dataManager).execute(new String[0]);

        Note expected = Note.builder().title("Shopping").number(-7)
                .date(LocalDateTime.of(2024, 2, 29, 9, 5)).build();
        assertArrayEquals(new Note[]{expected}, dataManager.getData());
        String messages = output();
        assertTrue(messages.contains("Введите целое положительное число"));
        assertTrue(messages.contains("Число должно быть в диапазоне от 1 до 10"));
        assertTrue(messages.contains("Заголовок не может быть пустым"));
        assertTrue(messages.contains("Введите целое число"));
        assertTrue(messages.contains("Неверный формат даты"));
        assertTrue(messages.contains("[0] " + expected));
    }

    @Test
    void acceptsTenNotesAndKeepsTheirInputOrder() {
        StringBuilder dialog = new StringBuilder("10\n");
        Note[] expected = new Note[10];
        for (int i = 0; i < expected.length; i++) {
            String title = "item " + i;
            int number = 9 - i;
            dialog.append(title).append('\n').append(number).append("\n2025-01-02 18:30\n");
            expected[i] = Note.builder().title(title).number(number)
                    .date(LocalDateTime.of(2025, 1, 2, 18, 30)).build();
        }
        dataManager.setData(new Note[]{expected[9]});
        input(dialog.toString());

        new ManualInputCommand(dataManager).execute(new String[0]);

        assertArrayEquals(expected, dataManager.getData());
        assertTrue(output().contains("Введите данные для заметки #10"));
    }
}
