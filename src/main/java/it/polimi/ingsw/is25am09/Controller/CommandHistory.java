package it.polimi.ingsw.is25am09.Controller;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Command history manager that maintains a queue of executed commands.
 * Supports adding commands to history and executing queued commands.
 */
public class CommandHistory {
    private Queue<Command> commands;

    /**
     * Constructs a new empty command history.
     */
    public CommandHistory() {
        this.commands = new LinkedList<>();
    }

    /**
     * Adds a command to the end of the queue.
     * @param command the command to add to history
     */
    public void push(Command command) {
        this.commands.add(command); // adds to the end of the queue as last element
    }

    /**
     * Executes and removes the next command from the queue.
     * Does nothing if the queue is empty.
     */
    public void pop(){
        if  (!this.commands.isEmpty()) {
            this.commands.peek().execute();
            this.commands.remove();
            return;
        }
    }

    /**
     * Returns the number of commands currently in the queue.
     * @return the size of the command queue
     */
    public int size(){
        return this.commands.size();
    }
}
