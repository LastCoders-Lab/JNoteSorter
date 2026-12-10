package xyz.lastcoderslab.jnotes;

import org.jline.builtins.Completers.FilesCompleter;
import org.jline.reader.Candidate;
import org.jline.reader.EndOfFileException;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.reader.ParsedLine;
import org.jline.reader.Parser;
import org.jline.reader.UserInterruptException;
import org.jline.reader.impl.DefaultParser;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import xyz.lastcoderslab.jnotes.command.*;
import xyz.lastcoderslab.jnotes.manager.DataManager;
import xyz.lastcoderslab.jnotes.manager.sort.SortStrategies;
import xyz.lastcoderslab.jnotes.tools.Message;
import xyz.lastcoderslab.jnotes.tools.MessageType;
import xyz.lastcoderslab.jnotes.tools.TextColor;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;
import java.util.function.Supplier;

public class Application {
    private InputMode inputMode = InputMode.COMMAND;
    private String pendingCommand;
    private final FilesCompleter files = new FilesCompleter(Path.of("").toAbsolutePath());
    private final DefaultParser parser = new DefaultParser() {
        @Override
        public boolean isDelimiterChar(CharSequence buffer, int position) {
            return inputMode == InputMode.COMMAND && super.isDelimiterChar(buffer, position);
        }
    }.escapeChars(null);

    Map<String, ICommand> commands = new LinkedHashMap<>();

    private enum InputMode {
        COMMAND, PLAIN, CONFIRM_SAVE, SAVE_ACTION, SAVE_PATH
    }

    public void run() {
        if (System.console() != null && runWithTerminal()) {
            return;
        }
        Scanner scanner = new Scanner(System.in);
        runSession(() -> scanner.hasNextLine() ? scanner.nextLine() : null);
    }

    private boolean runWithTerminal() {
        Terminal terminal;
        try {
            terminal = TerminalBuilder.builder().dumb(false).build();
        } catch (IOException | IllegalStateException e) {
            return false;
        }

        try (terminal) {
            LineReader reader = LineReaderBuilder.builder()
                    .terminal(terminal)
                    .parser(parser)
                    .option(LineReader.Option.DISABLE_EVENT_EXPANSION, true)
                    .completer(this::completeCommand)
                    .build();
            runSession(() -> {
                try {
                    return reader.readLine("");
                } catch (EndOfFileException e) {
                    return null;
                }
            });
        } catch (UserInterruptException e) {
            return true;
        } catch (IOException e) {
            Message.send("Ошибка терминала: " + e.getMessage(), MessageType.ERROR);
        }
        return true;
    }

    void completeCommand(LineReader reader, ParsedLine line, List<Candidate> candidates) {
        if (inputMode == InputMode.SAVE_PATH) {
            completePath(reader, line, candidates);
            return;
        }
        if (inputMode != InputMode.COMMAND) {
            return;
        }
        int position = line.wordIndex();
        if (position == 0) {
            commands.keySet().forEach(name -> candidates.add(new Candidate(name)));
            return;
        }

        List<String> words = line.words();
        switch (words.getFirst()) {
            case "/sort" -> {
                if (position == 1) {
                    SortStrategies.available().keySet().forEach(name -> candidates.add(new Candidate(name)));
                }
                List<String> previousArguments = words.subList(1, position);
                for (String field : SortCommand.availableFields()) {
                    if (!previousArguments.contains(field)) {
                        candidates.add(new Candidate(field));
                    }
                }
                if (!previousArguments.contains("even")) {
                    candidates.add(new Candidate("even"));
                }
                if (!previousArguments.contains(SortCommand.DESCENDING_MODE)) {
                    candidates.add(new Candidate(SortCommand.DESCENDING_MODE));
                }
            }
            case "/benchmark" -> {
                if (position == 1) {
                    candidates.add(new Candidate("even"));
                }
            }
            case "/load" -> {
                boolean pathPosition = position == 1 || position == 2 && isCountArgument(words.get(1));
                if (pathPosition && !isCountArgument(line.word())) {
                    completePath(reader, line, candidates);
                }
            }
            case "/save" -> {
                List<String> previousArguments = words.subList(1, position);
                if (!previousArguments.contains("add")) {
                    candidates.add(new Candidate("add"));
                }
                if (previousArguments.stream().allMatch("add"::equals)) {
                    completePath(reader, line, candidates);
                }
            }
        }
    }

    private static boolean isCountArgument(String word) {
        return word.matches("[+-]?\\d+");
    }

    private void completePath(LineReader reader, ParsedLine line, List<Candidate> candidates) {
        String prefix = line.word().substring(0, line.wordCursor());
        if (File.separatorChar == '\\' && prefix.lastIndexOf('\\') > prefix.lastIndexOf('/')) {
            reader.unsetOpt(LineReader.Option.USE_FORWARD_SLASH);
        } else {
            reader.setOpt(LineReader.Option.USE_FORWARD_SLASH);
        }
        files.complete(reader, line, candidates);
    }

    private void runSession(Supplier<String> readLine) {
        InputStream originalInput = System.in;
        try {
            System.setIn(new LineInputStream(() -> readDialogueLine(readLine)));
            registerCommands();
            System.out.println(TextColor.ORANGE.format("""
                    |~~~~~~~~~~~~~~~~~~~~~~~|
                    | J N o t e S o r t e r |
                    |~~~~~~~~~~~~~~~~~~~~~~~|"""));
            System.out.println();
            dialog(readLine);
        } finally {
            System.setIn(originalInput);
        }
    }

    private String readDialogueLine(Supplier<String> readLine) {
        String line = readLine.get();
        if (line != null && (inputMode == InputMode.CONFIRM_SAVE || inputMode == InputMode.SAVE_ACTION)) {
            String answer = line.strip();
            if (answer.startsWith("/")) {
                pendingCommand = answer;
                return null;
            }
            switch (answer.toLowerCase(Locale.ROOT)) {
                case "y", "yes" -> inputMode = inputMode == InputMode.CONFIRM_SAVE
                        ? InputMode.SAVE_ACTION : InputMode.SAVE_PATH;
                case "n", "no" -> inputMode = inputMode == InputMode.CONFIRM_SAVE
                        ? InputMode.PLAIN : InputMode.SAVE_PATH;
            }
        }
        return line;
    }

    private void registerCommands() {
        DataManager dataManager = DataManager.getInstance();
        commands.put("/generate", new GenerateCommand(dataManager));
        commands.put("/load", new LoadCommand());
        commands.put("/save", new SaveCommand());
        commands.put("/sort", new SortCommand());
        commands.put("/benchmark", new BenchmarkCommand(dataManager));
        commands.put("/manual", new ManualInputCommand(dataManager));
        commands.put("/count", new CountCommand(dataManager));
        HelpCommand helpCommand = new HelpCommand(this::help);
        commands.put(helpCommand.getName(), helpCommand);
        commands.put("/exit", new ExitCommand());
    }

    private void dialog(Supplier<String> readLine) {
        System.out.println(help());
        while (true) {
            inputMode = InputMode.COMMAND;
            String line = pendingCommand;
            pendingCommand = null;
            if (line == null) {
                line = readLine.get();
            }
            if (line == null) {
                return;
            }
            line = line.stripTrailing();
            List<String> words = parser.parse(line, line.length(), Parser.ParseContext.ACCEPT_LINE).words();
            if (words.isEmpty() || !words.getFirst().startsWith("/")) {
                Message.send("Неверный формат команды", MessageType.ERROR);
                continue;
            }

            String name = words.getFirst();
            ICommand command = commands.get(name);
            if (command == null) {
                Message.send("Неизвестная команда", MessageType.ERROR);
                continue;
            }
            inputMode = name.equals("/sort") || name.equals("/count") ? InputMode.CONFIRM_SAVE : InputMode.PLAIN;
            command.execute(words.subList(1, words.size()).toArray(String[]::new));
            if (name.equals("/exit")) {
                return;
            }
        }
    }

    public String help() {
        StringBuilder text = new StringBuilder(Message.get("Доступные команды:", MessageType.MAIN));
        for (ICommand command : commands.values()) {
            text.append(System.lineSeparator()).append(command.help().stripTrailing());
        }
        return text.append(System.lineSeparator()).toString();
    }

    private static final class LineInputStream extends InputStream {
        private final Supplier<String> readLine;
        private ByteArrayInputStream buffer = new ByteArrayInputStream(new byte[0]);

        private LineInputStream(Supplier<String> readLine) {
            this.readLine = readLine;
        }

        @Override
        public int read() {
            return ensureLine() ? buffer.read() : -1;
        }

        @Override
        public int read(byte[] bytes, int offset, int length) {
            Objects.checkFromIndexSize(offset, length, bytes.length);
            if (length == 0) {
                return 0;
            }
            return ensureLine() ? buffer.read(bytes, offset, length) : -1;
        }

        // Сканер получает одну строку за чтение и успевает вывести следующий вопрос.
        private boolean ensureLine() {
            if (buffer.available() > 0) {
                return true;
            }
            String line = readLine.get();
            if (line == null) {
                return false;
            }
            buffer = new ByteArrayInputStream((line + "\n").getBytes(Charset.defaultCharset()));
            return true;
        }
    }
}
