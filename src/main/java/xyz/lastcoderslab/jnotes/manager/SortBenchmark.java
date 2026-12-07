package xyz.lastcoderslab.jnotes.manager;

import com.sun.management.ThreadMXBean;
import xyz.lastcoderslab.jnotes.entity.NoteList;
import xyz.lastcoderslab.jnotes.entity.Note;
import xyz.lastcoderslab.jnotes.manager.sort.EvenNumberSorter;
import xyz.lastcoderslab.jnotes.manager.sort.SortStrategy;

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.OptionalLong;
import java.util.function.BiConsumer;
import java.util.function.LongSupplier;

public final class SortBenchmark {
    public static final int WARMUP_ROUNDS = 2;
    public static final int SAMPLE_COUNT = 7;

    private static final Comparator<Note> ORDER = Comparator.naturalOrder();

    private final LongSupplier nanoTime;
    private final LongSupplier allocatedBytes;

    public SortBenchmark() {
        this(System::nanoTime, allocationCounter());
    }

    SortBenchmark(LongSupplier nanoTime, LongSupplier allocatedBytes) {
        this.nanoTime = nanoTime;
        this.allocatedBytes = allocatedBytes;
    }

    public List<Result> measure(Note[] notes, Map<String, SortStrategy> strategies) {
        return measure(NoteList.wrap(notes), strategies);
    }

    public List<Result> measure(NoteList notes, Map<String, SortStrategy> strategies) {
        return measure(notes, strategies, (working, strategy) -> strategy.sort(working, ORDER));
    }

    public List<Result> measureEven(Note[] notes, Map<String, SortStrategy> strategies) {
        return measureEven(NoteList.wrap(notes), strategies);
    }

    public List<Result> measureEven(NoteList notes, Map<String, SortStrategy> strategies) {
        return measure(notes, strategies, EvenNumberSorter::sort);
    }

    private List<Result> measure(NoteList notes, Map<String, SortStrategy> strategies,
                                 BiConsumer<NoteList, SortStrategy> operation) {
        NoteList snapshot = notes.copy();
        List<Trial> trials = new ArrayList<>();
        strategies.forEach((name, strategy) -> trials.add(new Trial(name, strategy)));

        for (int round = 0; round < WARMUP_ROUNDS + SAMPLE_COUNT; round++) {
            int sample = round - WARMUP_ROUNDS;

            for (int offset = 0; offset < trials.size(); offset++) {
                Trial trial = trials.get((round + offset) % trials.size());
                NoteList working = snapshot.copy();

                if (sample < 0) {
                    operation.accept(working, trial.strategy());
                } else {
                    measureSort(trial, working, sample, operation);
                }
            }
        }

        return trials.stream().map(Trial::result).toList();
    }

    private void measureSort(Trial trial, NoteList notes, int sample, BiConsumer<NoteList, SortStrategy> operation) {
        long bytesBefore = allocatedBytes.getAsLong();
        long startedAt = nanoTime.getAsLong();

        operation.accept(notes, trial.strategy());

        long elapsed = nanoTime.getAsLong() - startedAt;
        long bytesAfter = allocatedBytes.getAsLong();
        trial.durations()[sample] = elapsed;
        trial.allocations()[sample] = bytesBefore >= 0 && bytesAfter >= bytesBefore
                ? bytesAfter - bytesBefore
                : -1;
    }

    private static LongSupplier allocationCounter() {
        if (ManagementFactory.getThreadMXBean() instanceof ThreadMXBean bean
                && bean.isThreadAllocatedMemorySupported()
                && bean.isThreadAllocatedMemoryEnabled()) {
            return bean::getCurrentThreadAllocatedBytes;
        }
        return () -> -1;
    }

    private static long median(long[] samples) {
        for (int index = 1; index < samples.length; index++) {
            long value = samples[index];
            int position = index;
            while (position > 0 && samples[position - 1] > value) {
                samples[position] = samples[position - 1];
                position--;
            }
            samples[position] = value;
        }
        return samples[samples.length / 2];
    }

    public record Result(String algorithm, long medianNanos, OptionalLong medianAllocatedBytes) {
    }

    private record Trial(String name, SortStrategy strategy, long[] durations, long[] allocations) {
        Trial(String name, SortStrategy strategy) {
            this(name, strategy, new long[SAMPLE_COUNT], new long[SAMPLE_COUNT]);
        }

        Result result() {
            OptionalLong memory = OptionalLong.empty();
            if (hasAllAllocations()) {
                memory = OptionalLong.of(median(allocations));
            }
            return new Result(name, median(durations), memory);
        }

        private boolean hasAllAllocations() {
            for (long allocation : allocations) {
                if (allocation < 0) {
                    return false;
                }
            }
            return true;
        }
    }
}
