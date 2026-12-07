package xyz.lastcoderslab.jnotes.command;

import xyz.lastcoderslab.jnotes.tools.Message;
import xyz.lastcoderslab.jnotes.tools.MessageType;
import xyz.lastcoderslab.jnotes.tools.TextColor;

import java.util.function.Supplier;

public class HelpCommand implements ICommand {
    private final Supplier<String> commandList;

    public HelpCommand(Supplier<String> commandList) {
        this.commandList = commandList;
    }

    @Override
    public String getName() {
        return "/help";
    }

    @Override
    public String getDescription() {
        return "Показать список команд";
    }

    @Override
    public void execute(String[] args) {
        if (args.length > 0) {
            Message.send("Формат команды: " + getName(), MessageType.ERROR);
            return;
        }
        Message.send(commandList.get());
    }

    @Override
    public String help() {
        return TextColor.BOLD + TextColor.YEllOW.format(getName()) + " - " + getDescription();
    }
}
