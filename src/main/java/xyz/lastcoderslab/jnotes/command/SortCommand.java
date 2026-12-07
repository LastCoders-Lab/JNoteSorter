package xyz.lastcoderslab.jnotes.command;

import xyz.lastcoderslab.jnotes.entity.NoteList;
import xyz.lastcoderslab.jnotes.manager.DataManager;
import xyz.lastcoderslab.jnotes.manager.sort.EvenNumberSorter;
import xyz.lastcoderslab.jnotes.manager.sort.SortStrategies;
import xyz.lastcoderslab.jnotes.manager.sort.SortStrategy;
import xyz.lastcoderslab.jnotes.tools.Message;
import xyz.lastcoderslab.jnotes.tools.MessageType;
import xyz.lastcoderslab.jnotes.tools.TextColor;

import java.util.Comparator;

public class SortCommand implements ICommand {
    private static final String ALGORITHMS = String.join("|", SortStrategies.available().keySet());
    private static final String EVEN_MODE = "even";
    private static final String USAGE = " [" + ALGORITHMS + "] [" + EVEN_MODE + "]";

    @Override
    public String getName() {
        return "/sort";
    }

    @Override
    public String getDescription() {
        return "Выполнить сортировку";
    }

    @Override
    public void execute(String[] args) {
        boolean evenOnly = args.length == 2;
        if (args.length == 0 || args.length > 2 || (evenOnly && !EVEN_MODE.equals(args[1]))) {
            Message.send("Формат команды: " + getName() + USAGE, MessageType.ERROR);
            return;
        }

        SortStrategy strategy = SortStrategies.available().get(args[0]);
        if (strategy == null) {
            Message.send("Неизвестный алгоритм. Доступны " + ALGORITHMS.replace("|", ", "), MessageType.ERROR);
            return;
        }

        DataManager dataManager = DataManager.getInstance();
        NoteList notes = dataManager.getNotes();
        if (notes == null || notes.isEmpty()) {
            Message.send("Нет заметок для сортировки. Используйте /generate", MessageType.ERROR);
            return;
        }

        if (evenOnly) {
            EvenNumberSorter.sort(notes, strategy);
        } else {
            strategy.sort(notes, Comparator.naturalOrder());
        }
        Message.send("Отсортированные заметки:");
        Message.send(dataManager.dataToPrint());

        new SaveCommand().promptAndSaveAfterSort();
    }

    @Override
    public String help() {
        return TextColor.BOLD + "" + TextColor.YEllOW + getName() + TextColor.RESET
                + TextColor.BLUE + USAGE + TextColor.RESET + " - " + getDescription()
                + " (even — только чётные номера)";
    }
}
