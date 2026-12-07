package xyz.lastcoderslab.jnotes.command;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

import xyz.lastcoderslab.jnotes.entity.Note;
import xyz.lastcoderslab.jnotes.manager.JsonCollectionService;
import xyz.lastcoderslab.jnotes.manager.DataManager;
import xyz.lastcoderslab.jnotes.tools.Message;
import xyz.lastcoderslab.jnotes.tools.MessageType;
import xyz.lastcoderslab.jnotes.tools.TextColor;

import static xyz.lastcoderslab.jnotes.manager.JsonCollectionService.DEFAULT_FILE;

public class LoadCommand implements ICommand {
    private static final String ARGUMENTS = " [путь] [количество]";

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
        if (args.length > 2) {
            Message.send("Формат команды: " + getName() + ARGUMENTS, MessageType.ERROR);
            return;
        }

        String pathString = args.length == 0 ? DEFAULT_FILE : args[0];
        try {
            if (!Files.isRegularFile(Path.of(pathString))) {
                Message.send("Некорректный путь: ожидается существующий файл " + pathString,
                        MessageType.ERROR);
                return;
            }
            Note[] notes = JsonCollectionService.readFromFile(pathString);
            int size = args.length == 2 ? Integer.parseInt(args[1]) : notes.length;
            if (size < 0 || size > notes.length) {
                Message.send("Количество заметок должно быть от 0 до " + notes.length, MessageType.ERROR);
                return;
            }
            DataManager dataManager = DataManager.getInstance();
            dataManager.fillNotes(size, index -> notes[index]);
            Message.send("Загружен массив:");
            Message.send(dataManager.dataToPrint());
            Message.send("Используйте его для последующих сортировок");
        } catch (NumberFormatException e) {
            Message.send("Количество заметок должно быть целым числом", MessageType.ERROR);
        } catch (InvalidPathException e) {
            Message.send("Некорректный путь: " + e.getMessage(), MessageType.ERROR);
        } catch (IOException e) {
            Message.send("Ошибка чтения JSON: " + e.getMessage(), MessageType.ERROR);
        }
    }

    @Override
    public String help() {
        String help = TextColor.BOLD + "" + TextColor.YEllOW + getName() + TextColor.RESET +
                TextColor.BLUE + ARGUMENTS + TextColor.RESET + " - " + getDescription()
                + " (по умолчанию " + DEFAULT_FILE + ")";
        return help;
    }
}
