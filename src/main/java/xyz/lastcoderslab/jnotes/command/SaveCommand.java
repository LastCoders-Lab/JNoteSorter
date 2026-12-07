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
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Scanner;

import static xyz.lastcoderslab.jnotes.json.JsonCollectionService.DEFAULT_FILE;

public class SaveCommand implements ICommand {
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
        NoteList notes = DataManager.getInstance().getNotes();
        if (notes == null || notes.isEmpty()) {
            Message.send("Нет заметок для сохранения. Используйте /generate", MessageType.ERROR);
            return;
        }

        String filePath = args.length == 0 ? DEFAULT_FILE : String.join(" ", args);
        saveNotes(filePath, notes);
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

        if (!askYesNo(scanner, questionPrompt).orElse(false)) {
            Message.send("Сохранение отменено.");
            return;
        }

        Optional<Boolean> overwrite = askYesNo(scanner,
                "Перезаписать данные? (y - перезаписать / n - добавить после всех данных): ");
        if (overwrite.isEmpty()) {
            Message.send("Сохранение отменено.");
            return;
        }
        if (!overwrite.get()) {
            appendNotes(scanner, notesToSave);
            return;
        }

        Message.send("Введите путь к файлу или нажмите Enter для " + DEFAULT_FILE);
        if (!scanner.hasNextLine()) {
            Message.send("Сохранение отменено.");
            return;
        }
        String input = scanner.nextLine().strip();
        saveNotes(input.isEmpty() ? DEFAULT_FILE : input, notesToSave);
    }

    private void appendNotes(Scanner scanner, List<Note> notesToSave) {
        while (true) {
            Message.send("Введите путь к существующему JSON-файлу:");
            if (!scanner.hasNextLine()) {
                Message.send("Сохранение отменено.");
                return;
            }
            String filePath = scanner.nextLine().strip();
            if (filePath.isEmpty()) {
                Message.send("Для добавления укажите путь к файлу.", MessageType.ERROR);
                continue;
            }

            try {
                Path path = Path.of(filePath);
                if (!Files.isRegularFile(path)) {
                    Message.send("Ожидается существующий файл: " + filePath, MessageType.ERROR);
                    continue;
                }
                Note[] existingNotes = JsonCollectionService.readFromFile(filePath);
                NoteList notes = NoteList.generate(existingNotes.length + notesToSave.size(), index ->
                        index < existingNotes.length ? existingNotes[index]
                                : notesToSave.get(index - existingNotes.length));
                JsonCollectionService.writeNotesToExistingFile(path, notes);
                reportSaved(filePath);
                return;
            } catch (IOException | InvalidPathException e) {
                Message.send("Ошибка сохранения: " + e.getMessage(), MessageType.ERROR);
            }
        }
    }

    private void saveNotes(String filePath, List<Note> notes) {
        try {
            JsonCollectionService.writeNotesToFile(filePath, notes);
            reportSaved(filePath);
        } catch (IOException | InvalidPathException e) {
            Message.send("Ошибка сохранения: " + e.getMessage(), MessageType.ERROR);
        }
    }

    private void reportSaved(String filePath) {
        Message.send("Ваш массив сохранен в файле: " + filePath);
    }

    private Optional<Boolean> askYesNo(Scanner scanner, String prompt) {
        while (true) {
            Message.send(prompt);
            if (!scanner.hasNextLine()) {
                return Optional.empty();
            }
            String input = scanner.nextLine().trim().toLowerCase(Locale.ROOT);

            if (input.equals("y") || input.equals("yes")) {
                return Optional.of(true);
            }
            if (input.equals("n") || input.equals("no")) {
                return Optional.of(false);
            }
            Message.send("Некорректный ввод. Введите y (yes) или n (no).", MessageType.ERROR);
        }
    }

    @Override
    public String help() {
        return TextColor.BOLD + "" + TextColor.YEllOW + getName() + TextColor.RESET
                + " [путь] - " + getDescription() + " (по умолчанию " + DEFAULT_FILE + ")";
    }
}
