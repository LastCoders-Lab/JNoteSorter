package xyz.lastcoderslab.jnotes.command;

import xyz.lastcoderslab.jnotes.entity.Note;
import xyz.lastcoderslab.jnotes.manager.DataManager;
import xyz.lastcoderslab.jnotes.tools.Message;
import xyz.lastcoderslab.jnotes.tools.MessageType;
import xyz.lastcoderslab.jnotes.tools.TextColor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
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
        dataManager.fillNotes(size, this::readNote);
        Message.send("Ваш массив:");
        Message.send(dataManager.dataToPrint());
        Message.send("Используйте его для последующих сортировок");
    }

    private Note readNote(int index) {
        Message.send(TextColor.GREEN.format("Введите данные для заметки #" + (index + 1)));
        return Note.builder()
                .title(readTitle())
                .number(readNumber())
                .date(readDate())
                .build();
    }

    private int readSize() {
        while (true) {
            Message.send(TextColor.YEllOW.format("Введите количество заметок (от 1 до 10):"));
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
            Message.send(TextColor.YEllOW.format("Введите заголовок (непустая строка):"));
            String title = scanner.nextLine().trim();
            if (!title.isEmpty()) {
                return title;
            }
            Message.send("Заголовок не может быть пустым", MessageType.ERROR);
        }
    }

    private int readNumber() {
        while (true) {
            Message.send(TextColor.YEllOW.format("Введите номер (целое число):"));
            String input = scanner.nextLine().trim();
            if (input.matches("-?\\d+")) {
                return Integer.parseInt(input);
            }
            Message.send("Введите целое число", MessageType.ERROR);
        }
    }

    private LocalDateTime readDate() {
        while (true) {
            Message.send(TextColor.YEllOW.format("Введите дату и время в формате yyyy-MM-dd HH:mm:ss (секунды можно опустить). "
                    + "Нажмите Enter на пустой строке, чтобы использовать текущие дату и время."));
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
