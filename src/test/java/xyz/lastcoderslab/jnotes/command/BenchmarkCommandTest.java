package xyz.lastcoderslab.jnotes.command;

import com.sun.management.ThreadMXBean;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import xyz.lastcoderslab.jnotes.ConsoleTestSupport;
import xyz.lastcoderslab.jnotes.entity.Note;

import java.lang.management.ManagementFactory;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BenchmarkCommandTest extends ConsoleTestSupport {
    private final BenchmarkCommand command = new BenchmarkCommand(dataManager);

    @Test
    void reportsTimeForAllAlgorithmsWhenAllocationTrackingIsUnavailable() {
        var managementBean = ManagementFactory.getThreadMXBean();
        ThreadMXBean memory = managementBean instanceof ThreadMXBean bean ? bean : null;
        boolean enabled = memory != null && memory.isThreadAllocatedMemorySupported()
                && memory.isThreadAllocatedMemoryEnabled();
        try {
            if (enabled) {
                memory.setThreadAllocatedMemoryEnabled(false);
            }
            dataManager.setData(new Note[]{note("План", 1)});
            new BenchmarkCommand(dataManager).execute(new String[0]);
        } finally {
            if (enabled) {
                memory.setThreadAllocatedMemoryEnabled(true);
            }
        }

        List<String> rows = output().lines().filter(line -> line.endsWith("недоступно")).toList();
        assertEquals(3, rows.size());
        for (String row : rows) {
            assertTrue(row.matches("(merge|quick|heap)\\s*\\|\\s*\\d+\\.\\d{3}\\s*\\|\\s*недоступно"), row);
        }
    }

    // сравнение в обоих режимах сохраняет исходный порядок
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void printsMeasurementsForEachAlgorithmAndPreservesData(boolean evenOnly) {
        Note[] notes = {note("Январь", 8), note("Отчёт", 5), note("Архив", 2)};
        dataManager.setData(notes.clone());

        command.execute(evenOnly ? new String[]{"even"} : new String[0]);

        String report = output();
        assertEquals(evenOnly, report.contains("Режим even"));
        assertTrue(report.contains("Заметок: 3"));
        assertTrue(report.contains("Время, мс"));
        assertTrue(report.contains("Выделено в куче, байт"));
        for (String algorithm : List.of("merge", "quick", "heap")) {
            String row = algorithm + "\\s*\\|\\s*\\d+\\.\\d{3}\\s*\\|\\s*(\\d+|недоступно)";
            assertEquals(1L, report.lines().filter(line -> line.matches(row)).count(), report);
        }
        assertArrayEquals(notes, dataManager.getData());
    }

    @ParameterizedTest
    @ValueSource(strings = {"odd", "even extra"})
    void rejectsUnsupportedArguments(String arguments) {
        command.execute(arguments.split(" "));

        assertTrue(output().contains("Формат команды: /benchmark [even]"));
        assertFalse(output().contains("Время, мс"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void reportsWhenThereIsNothingToMeasure(Note[] notes) {
        dataManager.setData(notes);

        command.execute(new String[]{"even"});

        assertTrue(output().contains("Нет заметок для сравнения"));
        assertFalse(output().contains("Время, мс"));
        assertSame(notes, dataManager.getData());
    }
}
