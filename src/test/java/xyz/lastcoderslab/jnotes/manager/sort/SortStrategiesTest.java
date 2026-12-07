package xyz.lastcoderslab.jnotes.manager.sort;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SortStrategiesTest {
    @Test
    void looksUpEachAlgorithmByItsCommandName() {
        Map<String, SortStrategy> available = SortStrategies.available();

        assertInstanceOf(MergeSortStrategy.class, available.get("merge"));
        assertInstanceOf(QuickSortStrategy.class, available.get("quick"));
        assertInstanceOf(HeapSortStrategy.class, available.get("heap"));
    }

    @Test
    void callersCannotWriteToTheRegistry() {
        Map<String, SortStrategy> available = SortStrategies.available();

        assertThrows(UnsupportedOperationException.class, () -> available.put("heap", available.get("heap")));
    }
}
