package xyz.lastcoderslab.jnotes.manager;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import xyz.lastcoderslab.jnotes.entity.Note;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class JsonCollectionService {
    public static final String DEFAULT_FILE = "examples/json/result.json";

    private static final ObjectMapper mapper = new ObjectMapper()
            .addMixIn(Note.class, NoteJsonMixin.class)
            .addMixIn(Note.Builder.class, BuilderJsonMixin.class)
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .enable(SerializationFeature.INDENT_OUTPUT);

    public static Note[] readFromFile(String filePath) throws IOException {
        Note[] notes = mapper.readValue(new File(filePath), Note[].class);
        if (notes == null) {
            throw new IOException("Ожидался JSON-массив заметок");
        }

        for (int index = 0; index < notes.length; index++) {
            Note note = notes[index];
            if (note == null || note.getTitle() == null || note.getTitle().isBlank()
                    || note.getNumber() == null || note.getDate() == null) {
                throw new IOException("Заметка [" + index + "] должна содержать название, номер и дату");
            }
        }
        return notes;
    }

    public static void writeToFile(String filePath, Note[] notes) {
        try {
            writeJson(filePath, notes);
        } catch (IOException e) {
            System.err.println("Ошибка записи JSON: " + e.getMessage());
        }
    }

    public static void writeNotesToFile(String filePath, List<Note> notes) throws IOException {
        writeJson(filePath, notes);
    }

    public static void writeNotesToExistingFile(Path file, List<Note> notes) throws IOException {
        try (OutputStream output = Files.newOutputStream(file, StandardOpenOption.WRITE,
                StandardOpenOption.TRUNCATE_EXISTING)) {
            mapper.writeValue(output, notes);
        }
    }

    private static void writeJson(String filePath, Object notes) throws IOException {
        Path file = Path.of(filePath).toAbsolutePath();
        Path parent = file.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        mapper.writeValue(file.toFile(), notes);
    }

    @JsonDeserialize(builder = Note.Builder.class)
    private abstract static class NoteJsonMixin {
    }

    @JsonPOJOBuilder(withPrefix = "")
    private abstract static class BuilderJsonMixin {
    }
}
