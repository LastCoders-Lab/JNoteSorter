package xyz.lastcoderslab.jnotes;

import org.jline.reader.Candidate;
import org.jline.reader.EndOfFileException;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.reader.ParsedLine;
import org.jline.reader.UserInterruptException;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import xyz.lastcoderslab.jnotes.command.*;
import xyz.lastcoderslab.jnotes.manager.DataManager;
import xyz.lastcoderslab.jnotes.manager.sort.SortStrategies;
import xyz.lastcoderslab.jnotes.tools.Message;
import xyz.lastcoderslab.jnotes.tools.MessageType;
import xyz.lastcoderslab.jnotes.tools.TextColor;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;
import java.util.function.Supplier;

public class Application {
    private boolean completingCommand;
    Map<String, ICommand> commands = new LinkedHashMap<>();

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

    private void completeCommand(LineReader reader, ParsedLine line, List<Candidate> candidates) {
        if (!completingCommand) {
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
                } else if (position == 2 && SortStrategies.available().containsKey(words.get(1))) {
                    candidates.add(new Candidate("even"));
                }
            }
            case "/benchmark" -> {
                if (position == 1) {
                    candidates.add(new Candidate("even"));
                }
            }
            case "/save" -> {
                if (!words.subList(1, position).contains("add")) {
                    candidates.add(new Candidate("add"));
                }
            }
        }
    }

    private void runSession(Supplier<String> readLine) {
        InputStream originalInput = System.in;
        try {
            System.setIn(new LineInputStream(readLine));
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
            String line;
            completingCommand = true;
            try {
                line = readLine.get();
            } finally {
                completingCommand = false;
            }
            if (line == null) {
                return;
            }
            String[] fields = line.split(" ");
            if (fields.length == 0 || !fields[0].startsWith("/")) {
                Message.send("Неверный формат команды", MessageType.ERROR);
                continue;
            }

            String name = fields[0];
            ICommand command = commands.get(name);
            if (command == null) {
                Message.send("Неизвесная команда", MessageType.ERROR);
                continue;
            }
            command.execute(Arrays.copyOfRange(fields, 1, fields.length));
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
