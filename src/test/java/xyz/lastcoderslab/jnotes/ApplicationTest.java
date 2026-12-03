package xyz.lastcoderslab.jnotes;

import org.junit.jupiter.api.Test;
import xyz.lastcoderslab.jnotes.entity.Note;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.SequenceInputStream;
import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApplicationTest extends ConsoleTestSupport {
    @Test
    void showsTheAvailableCommandsAndExits() {
        input("/exit\n");

        Main.main(new String[0]);

        String text = output();
        assertTrue(text.contains("Доступные команды"));
        for (String command : List.of("/generate", "/manual", "/load", "/save", "/sort", "/count", "/benchmark", "/exit")) {
            assertTrue(text.contains(command), command);
        }
        assertTrue(text.contains("Bye!"));
    }

    @Test
    void acceptsCommandsAfterErrorsAndSharesManualInputBetweenSortAndCount() {
        enterLines("sort", "/unknown", "/manual", "4",
                "Eight", "8", "2026-12-03 10:00",
                "Odd", "5", "2026-12-03 10:00",
                "Two", "2", "2026-12-03 10:00",
                "Two", "2", "2026-12-03 10:00",
                "/sort merge even", "/count 0", "/exit");

        Main.main(new String[0]);

        String text = output();
        assertEquals(2, text.lines().filter(line -> line.contains("ERROR:")).count());
        assertTrue(text.contains("Вхождений заметки [0]: 2"));
        assertTrue(text.contains("Bye!"));
        assertArrayEquals(new Note[]{note("Two", 2), note("Odd", 5), note("Two", 2), note("Eight", 8)},
                dataManager.getData());
    }

    // в интерактивной консоли каждое нажатие Enter передаёт очередную строку
    private void enterLines(String... lines) {
        List<InputStream> inputLines = Arrays.stream(lines)
                .<InputStream>map(line -> new ByteArrayInputStream((line + "\n").getBytes(Charset.defaultCharset())))
                .toList();
        System.setIn(new SequenceInputStream(Collections.enumeration(inputLines)));
    }
}
