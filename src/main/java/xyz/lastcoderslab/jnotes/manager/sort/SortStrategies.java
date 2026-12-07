package xyz.lastcoderslab.jnotes.manager.sort;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class SortStrategies {
    private static final Map<String, SortStrategy> AVAILABLE;

    static {
        Map<String, SortStrategy> strategies = new LinkedHashMap<>();
        strategies.put("merge", new MergeSortStrategy());
        strategies.put("quick", new QuickSortStrategy());
        strategies.put("heap", new HeapSortStrategy());
        AVAILABLE = Collections.unmodifiableMap(strategies);
    }

    private SortStrategies() {
    }

    public static Map<String, SortStrategy> available() {
        return AVAILABLE;
    }
}
