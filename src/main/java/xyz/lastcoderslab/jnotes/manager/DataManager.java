package xyz.lastcoderslab.jnotes.manager;

import net.datafaker.Faker;
import xyz.lastcoderslab.jnotes.entity.NoteList;
import xyz.lastcoderslab.jnotes.entity.Note;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.function.IntFunction;

public class DataManager {
    private NoteList notes;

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
        fillNotes(size, index -> {
            int number = faker.number().numberBetween(0, 10_000);
            String title = faker.commerce().productName();
            title = title.substring(0, 1).toUpperCase() + title.substring(1);
            LocalDateTime date = faker.timeAndDate().past(30, TimeUnit.DAYS).atZone(java.time.ZoneId.systemDefault()).toLocalDateTime();
            return Note.builder()
                    .title(title)
                    .date(date)
                    .number(number)
                    .build();
        });
        return notes.backingArray();
    }

    public void fillNotes(int size, IntFunction<Note> noteAt) {
        notes = NoteList.generate(size, noteAt);
    }

    public NoteList getNotes() {
        return notes;
    }


    public Note[] getData() {
        return notes == null ? null : notes.backingArray();
    }

    public void setData(Note[] data) {
        notes = data == null ? null : NoteList.wrap(data);
    }

    public static String dataToPrint(Note[] data) {
        return previewNotes(data == null ? null : NoteList.wrap(data));
    }

    private static String previewNotes(List<Note> data) {
        if (data == null || data.isEmpty()) {
            return "Массив пуст";
        }

        StringBuilder sb = new StringBuilder();

        int size = data.size();
        if (size <= 10) {
            for (int i = 0; i < size; i++) {
                sb.append("[").append(i).append("] ").append(data.get(i)).append("\n");
            }
        } else {
            for (int i = 0; i < 5; i++) {
                sb.append("[").append(i).append("] ").append(data.get(i)).append("\n");
            }
            sb.append("...\n");
            for (int i = size - 3; i < size; i++) {
                sb.append("[").append(i).append("] ").append(data.get(i)).append("\n");
            }
        }

        return sb.toString();
    }

    public String dataToPrint() {
        return previewNotes(notes);
    }

    public static String dataToPrintFull(Note[] data) {
        return printAllNotes(data == null ? null : NoteList.wrap(data));
    }

    private static String printAllNotes(List<Note> data) {
        if (data == null || data.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < data.size(); i++) {
            sb.append("[")
                    .append(i)
                    .append("] ")
                    .append(data.get(i))
                    .append("\n");
        }

        return sb.toString();
    }

    public String dataToPrintFull() {
        return printAllNotes(notes);
    }
}
