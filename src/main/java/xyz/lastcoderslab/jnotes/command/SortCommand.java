package xyz.lastcoderslab.jnotes.command;

import xyz.lastcoderslab.jnotes.entity.Note;
import xyz.lastcoderslab.jnotes.entity.NoteList;
import xyz.lastcoderslab.jnotes.manager.DataManager;
import xyz.lastcoderslab.jnotes.manager.sort.EvenNumberSorter;
import xyz.lastcoderslab.jnotes.manager.sort.SortStrategies;
import xyz.lastcoderslab.jnotes.manager.sort.SortStrategy;
import xyz.lastcoderslab.jnotes.tools.Message;
import xyz.lastcoderslab.jnotes.tools.MessageType;
import xyz.lastcoderslab.jnotes.tools.TextColor;

import java.util.Comparator;
import java.util.Map;
import java.util.Set;

public class SortCommand implements ICommand {
    public static final String DESCENDING_MODE = "desc";
    private static final String DEFAULT_ALGORITHM = "merge";
    private static final String ALGORITHMS = String.join("|", SortStrategies.available().keySet());
    private static final String EVEN_MODE = "even";
    private static final String USAGE = " [" + ALGORITHMS + "] [title|number|date]... [" + EVEN_MODE + "] ["
            + DESCENDING_MODE + "]";
    private static final Map<String, Comparator<Note>> FIELD_ORDERS = Map.of(
            "title", Comparator.comparing(Note::getTitle),
            "number", Comparator.comparingInt(Note::getNumber),
            "date", Comparator.comparing(Note::getDate));

    public static Set<String> availableFields() {
        return FIELD_ORDERS.keySet();
    }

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
        Map<String, SortStrategy> strategies = SortStrategies.available();
        SortStrategy strategy = args.length == 0 ? null : strategies.get(args[0]);
        int firstOption = strategy == null ? 0 : 1;
        if (strategy == null) {
            strategy = strategies.get(DEFAULT_ALGORITHM);
        }

        boolean evenOnly = false;
        boolean descending = false;
        Comparator<Note> order = null;
        for (int index = firstOption; index < args.length; index++) {
            String argument = args[index];
            if (!evenOnly && EVEN_MODE.equals(argument)) {
                evenOnly = true;
                continue;
            }
            if (!descending && DESCENDING_MODE.equals(argument)) {
                descending = true;
                continue;
            }

            Comparator<Note> fieldOrder = FIELD_ORDERS.get(argument);
            if (fieldOrder == null) {
                String error = index == 0 ? "Неизвестный алгоритм или поле" : "Неизвестный аргумент сортировки";
                Message.send(error + " «" + argument + "». Формат команды: " + getName() + USAGE,
                        MessageType.ERROR);
                return;
            }
            order = order == null ? fieldOrder : order.thenComparing(fieldOrder);
        }

        DataManager dataManager = DataManager.getInstance();
        NoteList notes = dataManager.getNotes();
        if (notes == null || notes.isEmpty()) {
            Message.send("Нет заметок для сортировки. Используйте /generate", MessageType.ERROR);
            return;
        }

        if (order == null) {
            order = evenOnly ? FIELD_ORDERS.get("number") : Comparator.naturalOrder();
        }
        if (descending) {
            order = order.reversed();
        }

        if (evenOnly) {
            EvenNumberSorter.sort(notes, strategy, order);
        } else {
            strategy.sort(notes, order);
        }
        Message.send("Отсортированные заметки:");
        Message.send(dataManager.dataToPrint());

        new SaveCommand().promptAndSaveAfterSort();
    }

    @Override
    public String help() {
        return TextColor.BOLD + "" + TextColor.YEllOW + getName() + TextColor.RESET
                + TextColor.BLUE + USAGE + TextColor.RESET + " - " + getDescription()
                + " (title — заголовок, number — номер, date — дата)"
                + System.lineSeparator() + "    Без алгоритма используется " + DEFAULT_ALGORITHM
                + ". Без полей — заголовок, номер, дата."
                + " " + DESCENDING_MODE + " — по убыванию, по умолчанию — по возрастанию."
                + System.lineSeparator() + "    even (доп. задание 1) — сортирует только заметки с чётным номером."
                + " Без полей — по номеру.";
    }
}
