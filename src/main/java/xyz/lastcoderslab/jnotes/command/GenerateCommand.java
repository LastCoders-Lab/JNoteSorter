package xyz.lastcoderslab.jnotes.command;

import xyz.lastcoderslab.jnotes.manager.DataManager;
import xyz.lastcoderslab.jnotes.tools.Message;
import xyz.lastcoderslab.jnotes.tools.MessageType;
import xyz.lastcoderslab.jnotes.tools.TextColor;

public class GenerateCommand implements ICommand{
    private final DataManager dataManager;

    public GenerateCommand(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    @Override
    public String getName() {
        return "/generate";
    }

    @Override
    public String getDescription() {
        return "Создает новый набор данных для сортировки";
    }

    @Override
    public void execute(String[] args) {
        if(args.length < 1) {
            Message.send("Не хватает аргументов", MessageType.ERROR);
            return;
        }
        if (args[0].matches("\\d+")) {
            dataManager.createNotesArray(Integer.parseInt(args[0]));
            Message.send("Ваш массив:");
            Message.send(dataManager.dataToPrint());
            Message.send("Используйте его для последующих сортировок");
            return;
        }
        Message.send("Значение аргумента должно быть целым положительным числом", MessageType.ERROR);
    }

    @Override
    public String help() {
        String help = TextColor.BOLD + "" + TextColor.YEllOW + getName() + TextColor.RESET +
                TextColor.BLUE + " [размерность]" + TextColor.RESET  +" - " + getDescription();
        return help;
    }
}
