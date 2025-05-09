package it.polimi.ingsw.is25am09.Controller;

import java.util.LinkedList;
import java.util.Queue;

public class CommandHistory {
    private Queue<Command> commands;

    public CommandHistory() {
        this.commands = new LinkedList<>();
    }

    public void push(Command command) {
        this.commands.add(command); // lo mette in fondo alla queue, come ultimo elemento
    }

    public void pop(){
        if  (!this.commands.isEmpty()) {
            this.commands.peek().execute();
            this.commands.remove();
            return;
        }
    }

    public int size(){
        return this.commands.size();
    }
}
