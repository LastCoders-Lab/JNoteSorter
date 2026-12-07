package xyz.lastcoderslab.jnotes.command;

import xyz.lastcoderslab.jnotes.manager.SortBenchmark;
import xyz.lastcoderslab.jnotes.entity.NoteList;
import xyz.lastcoderslab.jnotes.manager.DataManager;
import xyz.lastcoderslab.jnotes.manager.sort.SortStrategies;
import xyz.lastcoderslab.jnotes.tools.Message;
import xyz.lastcoderslab.jnotes.tools.MessageType;
import xyz.lastcoderslab.jnotes.tools.TextColor;

import java.util.List;
import java.util.Locale;

public final class BenchmarkCommand implements ICommand {
    private final DataManager dataManager;
    private final SortBenchmark benchmark = new SortBenchmark();

    public BenchmarkCommand(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    @Override
    public String getName() {
        return "/benchmark";
    }

    @Override
    public String getDescription() {
        return "Сравнить время и выделения памяти для сортировок";
    }

    @Override
    public void execute(String[] args) {
        boolean evenOnly = args.length == 1 && "even".equals(args[0]);
        if (args.length != 0 && !evenOnly) {
            Message.send("Формат команды: " + getName() + " [even]", MessageType.ERROR);
            return;
        }

        NoteList notes = dataManager.getNotes();
        if (notes == null || notes.isEmpty()) {
            Message.send("Нет заметок для сравнения. Используйте /generate", MessageType.ERROR);
            return;
        }

        List<SortBenchmark.Result> results = evenOnly
                ? benchmark.measureEven(notes, SortStrategies.available())
                : benchmark.measure(notes, SortStrategies.available());
        if (evenOnly) {
            Message.send("Режим even: сортировка по чётным номерам");
        }
        Message.send("Заметок: " + notes.size() + ". Медианы по " + SortBenchmark.SAMPLE_COUNT
                + " замерам после " + SortBenchmark.WARMUP_ROUNDS + " прогревов.");
        Message.send(String.format("%-10s | %12s | %s", "Алгоритм", "Время, мс", "Выделено в куче, байт"));

        for (SortBenchmark.Result result : results) {
            String memory = result.medianAllocatedBytes().isPresent()
                    ? Long.toString(result.medianAllocatedBytes().getAsLong())
                    : "недоступно";
            Message.send(String.format(Locale.ROOT, "%-10s | %12.3f | %s",
                    result.algorithm(), result.medianNanos() / 1_000_000.0, memory));
        }
    }

    @Override
    public String help() {
        return TextColor.BOLD + "" + TextColor.YEllOW + getName() + TextColor.RESET
                + TextColor.BLUE + " [even]" + TextColor.RESET + " - " + getDescription();
    }
}
