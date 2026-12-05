package xyz.lastcoderslab.jnotes;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import xyz.lastcoderslab.jnotes.entity.Note;
import xyz.lastcoderslab.jnotes.manager.DataManager;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@ResourceLock(Resources.SYSTEM_OUT)
@ResourceLock(Resources.SYSTEM_ERR)
@ResourceLock("java.lang.System.in")
@ResourceLock("DataManager")
public abstract class ConsoleTestSupport {
    protected final DataManager dataManager = DataManager.getInstance();

    private InputStream originalInput;
    private PrintStream originalOutput;
    private Note[] originalNotes;
    private final ByteArrayOutputStream console = new ByteArrayOutputStream();
    private PrintStream capturedOutput;

    @BeforeEach
    void setUpConsole() {
        originalInput = System.in;
        originalOutput = System.out;
        originalNotes = dataManager.getData();
        dataManager.setData(null);
        input("");
        capturedOutput = new PrintStream(console, true, StandardCharsets.UTF_8);
        System.setOut(capturedOutput);
    }

    @AfterEach
    void restoreConsole() {
        System.setIn(originalInput);
        System.setOut(originalOutput);
        capturedOutput.close();
        dataManager.setData(originalNotes);
    }

    protected void input(String text) {
        System.setIn(new ByteArrayInputStream(text.getBytes(Charset.defaultCharset())));
    }

    protected String output() {
        return console.toString(StandardCharsets.UTF_8);
    }

    protected static Note note(String title, int number) {
        return Note.builder().title(title).number(number)
                .date(LocalDateTime.of(2026, 12, 3, 10, 0)).build();
    }
}
