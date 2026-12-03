package xyz.lastcoderslab.jnotes.json;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import xyz.lastcoderslab.jnotes.entity.Note;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class JsonCollectionService {
    private static final ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT); // Красивое форматирование JSON с отступами

    public static Note[] readFromFile(String filePath) {
        File file = new File(filePath);

        try {
            return mapper.readValue(file, Note[].class);
        } catch (IOException e) {
            System.err.println("Ошибка чтения JSON: " + e.getMessage());
        }
        return new Note[0];
    }

    public static void writeToFile(String filePath, Note[] notes) {
        try {
            mapper.writeValue(new File(filePath), notes);
        } catch (IOException e) {
            System.err.println("Ошибка записи JSON: " + e.getMessage());
        }
    }
}
