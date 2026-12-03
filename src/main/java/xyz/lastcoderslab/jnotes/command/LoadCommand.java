package xyz.lastcoderslab.jnotes.command;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import xyz.lastcoderslab.jnotes.entity.Note;
import xyz.lastcoderslab.jnotes.json.JsonCollectionService;
import xyz.lastcoderslab.jnotes.manager.DataManager;
import xyz.lastcoderslab.jnotes.util.Message;
import xyz.lastcoderslab.jnotes.util.MessageType;
import xyz.lastcoderslab.jnotes.util.TextColor;

public class LoadCommand implements ICommand{

    @Override
    public String getName() {
        return "/load";
    }

    @Override
    public String getDescription() {
        return "Загрузить массив из файла";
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
        try {
            Note[] notes = JsonCollectionService.readFromFile(pathString);
            dataManager.setData(notes);
            Message.send("Загружен массив:");
            Message.send(dataManager.dataToPrint());
            Message.send("Используйте его для последующих сортировок");
        } catch (IOException e) {
            Message.send("Ошибка чтения JSON: " + e.getMessage(), MessageType.ERROR);
        }
    }

    @Override
    public String help() {
        String help = TextColor.BOLD + "" + TextColor.YEllOW + getName() + TextColor.RESET +
                TextColor.BLUE + " [path/to/file]"  + TextColor.RESET  +" - " + getDescription();
        return help;
    }
}
