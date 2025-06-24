package it.polimi.ingsw.is25am09.Controller;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.Queue;

/**
 * The type Command history.
 */
public class CommandHistory implements Serializable {
    private Queue<Command> commands;

    /**
     * Instantiates a new Command history.
     */
    public CommandHistory() {
        this.commands = new LinkedList<>();
    }

    /**
     * Push.
     *
     * @param command the command
     */
    public void push(Command command) {
        this.commands.add(command); // adds to the end of the queue as last element
    }

    /**
     * Pop.
     */
    public void pop(){
        if  (!this.commands.isEmpty()) {
            this.commands.peek().execute();
            this.commands.remove();
            return;
        }
    }

    /**
     * Size int.
     *
     * @return the int
     */
    public int size(){
        return this.commands.size();
    }
}
