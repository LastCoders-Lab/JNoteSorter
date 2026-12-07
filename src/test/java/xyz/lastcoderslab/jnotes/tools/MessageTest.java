package xyz.lastcoderslab.jnotes.tools;

import org.junit.jupiter.api.Test;
import xyz.lastcoderslab.jnotes.ConsoleTestSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MessageTest extends ConsoleTestSupport {
    @Test
    void formatsEachMessageTypeAndKeepsPlainTextIntact() {
        assertEquals(TextColor.BOLD.format("Текст"), Message.get("Текст", MessageType.MAIN));
        assertEquals(TextColor.GREEN.format("Текст"), Message.get("Текст", MessageType.NOTICE));
        assertEquals(TextColor.RED.format("ERROR: Текст"), Message.get("Текст", MessageType.ERROR));
        assertEquals("Текст", Message.get("Текст"));
    }

    @Test
    void printsEachMessageOnItsOwnLineAndResetsTheColor() {
        Message.send("Старт");
        Message.send("Готово", MessageType.NOTICE);

        assertEquals("Старт" + System.lineSeparator() + "\u001B[32mГотово\u001B[0m" + System.lineSeparator(), output());
    }
}
