package xyz.lastcoderslab.jnotes.command;

import xyz.lastcoderslab.jnotes.entity.NoteList;
import xyz.lastcoderslab.jnotes.manager.NoteCounter;
import xyz.lastcoderslab.jnotes.entity.Note;
import xyz.lastcoderslab.jnotes.manager.DataManager;
import xyz.lastcoderslab.jnotes.tools.Message;
import xyz.lastcoderslab.jnotes.tools.MessageType;
import xyz.lastcoderslab.jnotes.tools.TextColor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;

public final class CountCommand implements ICommand {
    @FunctionalInterface
    interface Counter {
        int count(List<Note> notes, Note sample) throws InterruptedException, ExecutionException;
    }

    private final DataManager dataManager;
    private final Counter counter;

    public CountCommand(DataManager dataManager) {
        this(dataManager, new NoteCounter()::count);
    }

    CountCommand(DataManager dataManager, Counter counter) {
        this.dataManager = dataManager;
        this.counter = counter;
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

        NoteList notes = dataManager.getNotes();
        if (notes == null || notes.isEmpty()) {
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

        if (index < 0 || index >= notes.size()) {
            Message.send("Допустимый индекс: от 0 до " + (notes.size() - 1), MessageType.ERROR);
            return;
        }

        try {
            Note sample = notes.get(index);
            int matches = counter.count(notes, sample);
            Message.send("Целевая заметка [" + index + "]: " + sample);
            Message.send("Вхождений заметки [" + index + "]: " + matches);

            if (matches > 0) {
                List<Note> repeatedNotes = new ArrayList<>();
                for (Note note : notes) {
                    if (Objects.equals(note, sample)) {
                        repeatedNotes.add(note);
                    }
                }

                new SaveCommand().promptAndSaveRepeatedNotes(repeatedNotes);
            }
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
