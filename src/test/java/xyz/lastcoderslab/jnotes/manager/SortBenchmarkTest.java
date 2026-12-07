package xyz.lastcoderslab.jnotes.manager;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import xyz.lastcoderslab.jnotes.entity.NoteList;
import xyz.lastcoderslab.jnotes.entity.Note;
import xyz.lastcoderslab.jnotes.manager.sort.SortStrategy;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalLong;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongSupplier;
import java.util.stream.LongStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class SortBenchmarkTest {
    // каждый запуск получает свой список с исходным порядком
    @Test
    void givesEachRunAFreshCopyWithoutChangingInput() {
        Note first = note(2);
        Note second = note(1);
        NoteList input = NoteList.wrap(new Note[]{first, second});
        List<Note> expected = List.of(first, second);
        Set<List<Note>> copies = Collections.newSetFromMap(new IdentityHashMap<>());
        List<String> starts = new ArrayList<>();
        Map<String, SortStrategy> strategies = new LinkedHashMap<>();

        for (String name : List.of("merge", "quick", "heap")) {
            strategies.put(name, (notes, order) -> {
                assertNotSame(input, notes);
                assertInstanceOf(NoteList.class, notes);
                assertTrue(copies.add(notes));
                assertEquals(expected, notes);
                assertTrue(order.compare(first, second) > 0);
                starts.add(name);
                notes.set(0, second);
                notes.set(1, first);
            });
        }

        List<SortBenchmark.Result> results = new SortBenchmark(new AtomicLong()::getAndIncrement, () -> -1)
                .measure(input, strategies);

        assertEquals(expected, input);
        assertEquals(strategies.size() * (SortBenchmark.WARMUP_ROUNDS + SortBenchmark.SAMPLE_COUNT), copies.size());
        assertEquals(List.of("merge", "quick", "heap", "quick", "heap", "merge"), starts.subList(0, 6));
        assertEquals(List.of("merge", "quick", "heap"),
                results.stream().map(SortBenchmark.Result::algorithm).toList());
    }

    // замеряет режим even на одинаковых копиях и не меняет исходный список
    @Test
    void measuresEvenSortingWithoutChangingInput() {
        Note eight = note("Аптека", 8);
        Note five = note(5);
        Note two = note("Встреча", 2);
        Note seven = note(7);
        NoteList input = NoteList.wrap(new Note[]{eight, five, two, seven});
        List<Note> expected = List.of(eight, five, two, seven);
        Set<List<Note>> copies = Collections.newSetFromMap(new IdentityHashMap<>());
        AtomicLong clock = new AtomicLong();
        AtomicLong allocated = new AtomicLong();
        SortStrategy strategy = (notes, order) -> {
            assertInstanceOf(NoteList.class, notes);
            assertTrue(copies.add(notes));
            assertEquals(List.of(eight, two), notes);
            assertTrue(order.compare(eight, two) > 0);
            notes.set(0, two);
            notes.set(1, eight);
            clock.addAndGet(600);
            allocated.addAndGet(96);
        };

        SortBenchmark.Result result = new SortBenchmark(clock::get, allocated::get)
                .measureEven(input, Map.of("stub", strategy))
                .getFirst();

        assertEquals(expected, input);
        assertEquals(SortBenchmark.WARMUP_ROUNDS + SortBenchmark.SAMPLE_COUNT, copies.size());
        assertEquals(600, result.medianNanos());
        assertEquals(OptionalLong.of(96), result.medianAllocatedBytes());
    }

    // возвращает замер, даже если чётную заметку не с чем сравнивать
    @Test
    void measuresEvenWhenThereIsNothingToReorder() {
        NoteList input = NoteList.wrap(new Note[]{note(5), note(2), note(7)});
        List<Note> expected = List.of(note(5), note(2), note(7));
        SortStrategy unexpectedStrategy = (notes, order) -> fail("сортировка здесь не нужна");

        SortBenchmark.Result result = new SortBenchmark(new AtomicLong()::getAndIncrement, () -> 0)
                .measureEven(input, Map.of("stub", unexpectedStrategy))
                .getFirst();

        assertEquals(expected, input);
        assertEquals(1, result.medianNanos());
        assertEquals(OptionalLong.of(0), result.medianAllocatedBytes());
    }

    // прогревы не попадают в медианы времени и выделений
    @Test
    void reportsMedianOfMeasuredRunsOnly() {
        LongSupplier clock = samplePairs(90, 20, 70, 10, 50, 30, 40);
        LongSupplier allocationCounter = samplePairs(1024, 0, 64, 512, 16, 512, 8);

        SortBenchmark.Result result = new SortBenchmark(clock, allocationCounter)
                .measure(new Note[]{note(1)}, Map.of("stub", (notes, order) -> {}))
                .getFirst();

        assertEquals(40, result.medianNanos());
        assertEquals(OptionalLong.of(64), result.medianAllocatedBytes());
    }

    // нулевые выделения отличаются от недоступного счётчика
    @ParameterizedTest
    @ValueSource(longs = {-1, 0})
    void distinguishesUnavailableAllocationCounterFromZero(long reading) {
        SortBenchmark.Result result = new SortBenchmark(new AtomicLong()::getAndIncrement, () -> reading)
                .measure(new Note[]{note(1)}, Map.of("stub", (notes, order) -> {}))
                .getFirst();

        assertEquals(1, result.medianNanos());
        assertEquals(reading < 0 ? OptionalLong.empty() : OptionalLong.of(0), result.medianAllocatedBytes());
    }

    // при сбросе счётчика во время одного замера остаётся только медиана времени
    @Test
    void omitsMemoryIfTheCounterDropsDuringASample() {
        LongSupplier bytes = samplePairs(100, 100, -1, 100, 100, 100, 100);
        SortBenchmark.Result result = new SortBenchmark(new AtomicLong()::getAndIncrement, bytes)
                .measure(new Note[]{note(1)}, Map.of("stub", (notes, order) -> {}))
                .getFirst();

        assertEquals(1, result.medianNanos());
        assertEquals(OptionalLong.empty(), result.medianAllocatedBytes());
    }

    private static LongSupplier samplePairs(long... deltas) {
        LongStream.Builder readings = LongStream.builder();
        long total = 100;
        for (long delta : deltas) {
            readings.add(total);
            total += delta;
            readings.add(total);
        }
        return readings.build().iterator()::nextLong;
    }

    private static Note note(int number) {
        return note("Банк", number);
    }

    private static Note note(String title, int number) {
        return Note.builder()
                .title(title)
                .number(number)
                .date(LocalDateTime.of(2026, 11, 1, 9, 0))
                .build();
    }
}
