package xyz.lastcoderslab.jnotes.manager;

import net.datafaker.Faker;
import xyz.lastcoderslab.jnotes.entity.Note;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class DataManager {
    private Note[] data;

    private static DataManager instance = null;

    private DataManager(){}

    public static DataManager getInstance() {
        if(instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    public Note[] createNotesArray(int size) {
        Faker faker = new Faker(new Locale("ru"));
        Note[] notesArray = new Note[size];
        for(int i = 0; i < size; i++) {
            String title = faker.commerce().productName();
            title = title.substring(0, 1).toUpperCase() + title.substring(1);
            LocalDateTime date = faker.timeAndDate().past(30, TimeUnit.DAYS).atZone(java.time.ZoneId.systemDefault()).toLocalDateTime();
            notesArray[i] = Note.builder()
                    .title(title)
                    .date(date)
                    .number(i)
                    .build();
        }
        setData(notesArray);
        return notesArray;
    }


    public Note[] getData() {
        return data;
    }

    public void setData(Note[] data) {
        this.data = data;
    }

    public static String dataToPrint(Note[] data) {
        if (data == null || data.length == 0) {
            return "Массив пуст";
        }

        StringBuilder sb = new StringBuilder();

        if (data.length <= 10) {
            for (int i = 0; i < data.length; i++) {
                sb.append("[").append(i).append("] ").append(data[i]).append("\n");
            }
        } else {
            for (int i = 0; i < 5; i++) {
                sb.append("[").append(i).append("] ").append(data[i]).append("\n");
            }
            sb.append("...\n");
            for (int i = data.length - 3; i < data.length; i++) {
                sb.append("[").append(i).append("] ").append(data[i]).append("\n");
            }
        }

        return sb.toString();
    }

    public String dataToPrint() {
        return dataToPrint(data);
    }

    public static String dataToPrintFull(Note[] data) {
        if (data == null || data.length == 0) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < data.length; i++) {
            sb.append("[")
                    .append(i)
                    .append("] ")
                    .append(data[i])
                    .append("\n");
        }

        return sb.toString();
    }

    public String dataToPrintFull() {
        return dataToPrintFull(data);
    }
}
