package xyz.lastcoderslab.jnotes.command;

import xyz.lastcoderslab.jnotes.collection.NoteList;
import xyz.lastcoderslab.jnotes.json.JsonCollectionService;
import xyz.lastcoderslab.jnotes.manager.DataManager;
import xyz.lastcoderslab.jnotes.util.Message;
import xyz.lastcoderslab.jnotes.util.MessageType;
import xyz.lastcoderslab.jnotes.util.TextColor;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class SaveCommand implements ICommand{
    @Override
    public String getName() {
        return "/save";
    }

    @Override
    public String getDescription() {
        return "Сохранить в файл";
    }

    @Override
    public void execute(String[] args) {
        if(args.length < 1) {
            Message.send("Не хватает аргументов", MessageType.ERROR);
            return;
        }

        String pathString = args[0];
        Path path = Paths.get(pathString);
        if (!Files.exists(path) || !Files.isRegularFile(path)) {
            Message.send("Некорректный путь");
            return;
        }

        DataManager dataManager = DataManager.getInstance();
        NoteList notes = dataManager.getNotes();
        if (notes == null || notes.isEmpty()) {
            Message.send("Нет заметок для сортировки. Используйте /generate", MessageType.ERROR);
            return;
        }

        JsonCollectionService.writeNotesToFile(pathString, notes);
        Message.send("Ваш массив сохранен в файле: " + pathString);
    }

    @Override
    public String help() {
        String help = TextColor.BOLD + "" + TextColor.YEllOW + getName() +
                TextColor.RESET  +" - " + getDescription();
        return help;
    }
}
