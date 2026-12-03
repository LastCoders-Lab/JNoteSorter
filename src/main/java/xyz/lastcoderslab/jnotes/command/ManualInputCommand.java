package xyz.lastcoderslab.jnotes.command;

import xyz.lastcoderslab.jnotes.entity.Note;
import xyz.lastcoderslab.jnotes.manager.DataManager;
import xyz.lastcoderslab.jnotes.util.Message;
import xyz.lastcoderslab.jnotes.util.MessageType;
import xyz.lastcoderslab.jnotes.util.TextColor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ManualInputCommand implements ICommand {
    private final DataManager dataManager;
    private final Scanner scanner = new Scanner(System.in); // свой Scanner
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm[:ss]")
            .withResolverStyle(ResolverStyle.STRICT);

    public ManualInputCommand(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    @Override
    public String getName() {
        return "/manual";
    }

    @Override
    public String getDescription() {
        return "Ручной ввод заметок";
    }

    @Override
    public void execute(String[] args) {
        int size = readSize();
        List<Note> notes = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            Message.send("Введите данные для заметки #" + (i + 1));
            String title = readTitle();
            int number = readNumber();
            LocalDateTime date = readDate();
            Note note = Note.builder()
                    .title(title)
                    .number(number)
                    .date(date)
                    .build();
            notes.add(note);
        }
        // Используем стрим для преобразования в массив (доп. задание 3)
        Note[] notesArray = notes.stream().toArray(Note[]::new);
        dataManager.setData(notesArray);
        Message.send("Ваш массив:");
        Message.send(dataManager.dataToPrint());
        Message.send("Используйте его для последующих сортировок");
    }

    private int readSize() {
        while (true) {
            Message.send("Введите количество заметок (от 1 до 10):");
            String input = scanner.nextLine().trim();
            if (input.matches("\\d+")) {
                int size = Integer.parseInt(input);
                if (size >= 1 && size <= 10) {
                    return size;
                }
                Message.send("Число должно быть в диапазоне от 1 до 10", MessageType.ERROR);
            } else {
                Message.send("Введите целое положительное число", MessageType.ERROR);
            }
        }
    }

    private String readTitle() {
        while (true) {
            Message.send("Введите заголовок (непустая строка):");
            String title = scanner.nextLine().trim();
            if (!title.isEmpty()) {
                return title;
            }
            Message.send("Заголовок не может быть пустым", MessageType.ERROR);
        }
    }

    private int readNumber() {
        while (true) {
            Message.send("Введите номер (целое число):");
            String input = scanner.nextLine().trim();
            if (input.matches("-?\\d+")) {
                return Integer.parseInt(input);
            }
            Message.send("Введите целое число", MessageType.ERROR);
        }
    }

    private LocalDateTime readDate() {
        while (true) {
            Message.send("Введите дату и время в формате yyyy-MM-dd HH:mm:ss (секунды можно опустить). "
                    + "Нажмите Enter на пустой строке, чтобы использовать текущие дату и время.");
            String input = scanner.nextLine().trim();
            if (input.isBlank()) {
                return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
            }

            try {
                return LocalDateTime.parse(input, DATE_FORMAT);
            } catch (DateTimeParseException e) {
                Message.send("Неверный формат даты. Попробуйте снова.", MessageType.ERROR);
            }
        }
    }

    @Override
    public String help() {
        return TextColor.BOLD + "" + TextColor.YEllOW + getName() + TextColor.RESET
                + " - " + getDescription();
    }
}
