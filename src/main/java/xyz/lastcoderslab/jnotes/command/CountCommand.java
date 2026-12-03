package xyz.lastcoderslab.jnotes.command;

import xyz.lastcoderslab.jnotes.entity.Note;
import xyz.lastcoderslab.jnotes.manager.DataManager;
import xyz.lastcoderslab.jnotes.search.NoteCounter;
import xyz.lastcoderslab.jnotes.util.Message;
import xyz.lastcoderslab.jnotes.util.MessageType;
import xyz.lastcoderslab.jnotes.util.TextColor;

import java.util.concurrent.ExecutionException;

public final class CountCommand implements ICommand {
    private final DataManager dataManager;
    private final NoteCounter counter = new NoteCounter();

    public CountCommand(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    @Override
    public String getName() {
        return "/count";
    }

    @Override
    public String getDescription() {
        return "Подсчитать вхождения заметки по её индексу";
    }

    @Override
    public void execute(String[] args) {
        if (args.length != 1) {
            Message.send("Формат команды: /count [индекс]", MessageType.ERROR);
            return;
        }

        Note[] notes = dataManager.getData();
        if (notes == null || notes.length == 0) {
            Message.send("Нет заметок для подсчёта. Используйте /generate", MessageType.ERROR);
            return;
        }

        int index;
        try {
            index = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            Message.send("Индекс должен быть целым числом", MessageType.ERROR);
            return;
        }

        if (index < 0 || index >= notes.length) {
            Message.send("Допустимый индекс: от 0 до " + (notes.length - 1), MessageType.ERROR);
            return;
        }

        try {
            int matches = counter.count(notes, notes[index]);
            Message.send("Вхождений заметки [" + index + "]: " + matches);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            Message.send("Подсчёт прерван", MessageType.ERROR);
        } catch (ExecutionException e) {
            Message.send("Не удалось подсчитать вхождения", MessageType.ERROR);
        }
    }

    @Override
    public String help() {
        return TextColor.BOLD + "" + TextColor.YEllOW + getName() + TextColor.RESET
                + TextColor.BLUE + " [индекс]" + TextColor.RESET + " - " + getDescription();
    }
}
