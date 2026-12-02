package xyz.lastcoderslab.jnotes.command;

import xyz.lastcoderslab.jnotes.entity.Note;
import xyz.lastcoderslab.jnotes.manager.DataManager;
import xyz.lastcoderslab.jnotes.sort.SortStrategies;
import xyz.lastcoderslab.jnotes.sort.SortStrategy;
import xyz.lastcoderslab.jnotes.util.Message;
import xyz.lastcoderslab.jnotes.util.MessageType;
import xyz.lastcoderslab.jnotes.util.TextColor;

import java.util.Comparator;

public class SortCommand implements ICommand {
    private static final String ALGORITHMS = String.join("|", SortStrategies.available().keySet());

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
        if (args.length != 1) {
            Message.send("Укажите один алгоритм: /sort [" + ALGORITHMS + "]", MessageType.ERROR);
            return;
        }

        SortStrategy strategy = SortStrategies.available().get(args[0]);
        if (strategy == null) {
            Message.send("Неизвестный алгоритм. Доступны " + ALGORITHMS.replace("|", ", "), MessageType.ERROR);
            return;
        }

        DataManager dataManager = DataManager.getInstance();
        Note[] notes = dataManager.getData();
        if (notes == null || notes.length == 0) {
            Message.send("Нет заметок для сортировки. Используйте /generate", MessageType.ERROR);
            return;
        }

        strategy.sort(notes, Comparator.naturalOrder());
        Message.send("Отсортированные заметки:");
        Message.send(dataManager.dataToPrint());
    }

    @Override
    public String help() {
        return TextColor.BOLD + "" + TextColor.YEllOW + getName() + TextColor.RESET
                + TextColor.BLUE + " [" + ALGORITHMS + "]" + TextColor.RESET + " - " + getDescription();
    }
}
