package xyz.lastcoderslab.jnotes.command;

import xyz.lastcoderslab.jnotes.collection.NoteList;
import xyz.lastcoderslab.jnotes.entity.Note;
import xyz.lastcoderslab.jnotes.json.JsonCollectionService;
import xyz.lastcoderslab.jnotes.manager.DataManager;
import xyz.lastcoderslab.jnotes.util.Message;
import xyz.lastcoderslab.jnotes.util.MessageType;
import xyz.lastcoderslab.jnotes.util.TextColor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class SaveCommand implements ICommand{
    private static final String DEFAULT_FILE = "examples/json/result.json";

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

     public void promptAndSaveAfterSort() {
        DataManager dataManager = DataManager.getInstance();
        NoteList sortedNotes = dataManager.getNotes();
        if (sortedNotes == null || sortedNotes.isEmpty()) {
            return;
        }
        promptAndSaveList(sortedNotes, "Сохранить отсортированные записи? (y/n): ");
    }

    public void promptAndSaveRepeatedNotes(List<Note> repeatedNotes) {
        if (repeatedNotes == null || repeatedNotes.isEmpty()) {
            return;
        }
        promptAndSaveList(repeatedNotes, "Сохранить список повторяющихся записей? (y/n): ");
    }

    private void promptAndSaveList(List<Note> notesToSave, String questionPrompt) {
        Scanner scanner = new Scanner(System.in);

        if (!askYesNo(scanner, questionPrompt)) {
            Message.send("Сохранение отменено.");
            return;
        }

        boolean overwrite = askYesNo(scanner, "Перезаписать данные? (y - перезаписать / n - добавить после всех данных): ");

        try {
            Path path = Paths.get(DEFAULT_FILE);
            boolean hasExistingData = Files.exists(path) && Files.size(path) > 0;

            if (!Files.exists(path)) {
                Files.createFile(path);
            }

            List<Note> finalNotes = new ArrayList<>();

            if (!overwrite && hasExistingData) {
                Note[] existingNotes = JsonCollectionService.readFromFile(DEFAULT_FILE);
                if (existingNotes != null) {
                    finalNotes.addAll(Arrays.asList(existingNotes));
                }
            }

            for (Note note : notesToSave) {
                finalNotes.add(note);
            }

            NoteList resultNoteList = NoteList.wrap(finalNotes.toArray(new Note[0]));
            JsonCollectionService.writeNotesToFile(DEFAULT_FILE, resultNoteList);

            Message.send("Ваш массив сохранен в файле: " + DEFAULT_FILE);
        } catch (IOException e) {
            Message.send("Ошибка при работе с файлом: " + e.getMessage(), MessageType.ERROR);
        }
    }

    private boolean askYesNo(Scanner scanner, String prompt) {
        while (true) {
            Message.send(prompt);
            String input = scanner.nextLine().trim().toLowerCase();

            if (input.equals("y") || input.equals("yes")) {
                return true;
            }
            if (input.equals("n") || input.equals("no")) {
                return false;
            }
            Message.send("Некорректный ввод. Введите y (yes) или n (no).", MessageType.ERROR);
        }
    }

    @Override
    public String help() {
        String help = TextColor.BOLD + "" + TextColor.YEllOW + getName() +
                TextColor.RESET  +" - " + getDescription();
        return help;
    }
}
