package xyz.lastcoderslab.jnotes.search;

import xyz.lastcoderslab.jnotes.entity.Note;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class NoteCounter {
    private final int parallelism;

    public NoteCounter() {
        this(Math.max(2, Runtime.getRuntime().availableProcessors()));
    }

    NoteCounter(int parallelism) {
        if (parallelism < 1) {
            throw new IllegalArgumentException("Число потоков должно быть положительным");
        }
        this.parallelism = parallelism;
    }

    public int count(Note[] notes, Note sample) throws InterruptedException, ExecutionException {
        Objects.requireNonNull(sample, "sample");
        int workers = Math.min(notes.length, parallelism);
        if (workers < 2) {
            return countRange(notes, sample, 0, notes.length);
        }

        int chunkSize = notes.length / workers;
        int remainder = notes.length % workers;
        List<Callable<Integer>> tasks = new ArrayList<>(workers);
        int nextStart = 0;

        for (int worker = 0; worker < workers; worker++) {
            int start = nextStart;
            int end = start + chunkSize + (worker < remainder ? 1 : 0);
            tasks.add(() -> countRange(notes, sample, start, end));
            nextStart = end;
        }

        try (ExecutorService executor = Executors.newFixedThreadPool(workers)) {
            int total = 0;
            for (Future<Integer> result : executor.invokeAll(tasks)) {
                total += result.get();
            }
            return total;
        }
    }

    private int countRange(Note[] notes, Note sample, int start, int end) {
        int matches = 0;
        for (int index = start; index < end; index++) {
            if (sample.equals(notes[index])) {
                matches++;
            }
        }
        return matches;
    }
}
