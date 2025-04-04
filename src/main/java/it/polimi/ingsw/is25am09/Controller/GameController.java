package it.polimi.ingsw.is25am09.Controller;

import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.HourGlass;
import it.polimi.ingsw.is25am09.Model.Player.Player;

public class Controller {
import it.polimi.ingsw.is25am09.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.Socket.JsonLayer.MessageType;

public class GameController {
    private GameInterface game;
    private final CommandHistory commandHistory;
    private Thread commandExecutor;
    private volatile boolean running;
    private int playersFinishedAssembling;

    public GameController(GameInterface game) {
        this.game = game;
        this.commandHistory = new CommandHistory();
        this.commandExecutor = null;
        this.running = true;
        this.playersFinishedAssembling = 0;
    }

    public void createAndAddToPileCommand(GameMessage message) {
        // Solo i messaggi di tipo ACTION dovrebbero creare comandi
        if (message.getMessageType() != MessageType.ACTION) {
            System.out.println("Non è un messaggio di azione: " + message.getMessageType());
            return;
        }

        Command command = CommandFactory.createCommand(message, this.game);
        synchronized (this.commandHistory) {
            if (command != null) {
                this.commandHistory.push(command);
                if (commandExecutor == null || !commandExecutor.isAlive()) {
                    commandExecutor = new Thread(() -> {
                        while(running){
                            this.executeCommand();
                        }
                    });
                    commandExecutor.start();
                }
                this.commandHistory.notify();
            } else {
                System.out.println("Command is not valid");
            }
        }
    }

    private void executeCommand() {
        synchronized (this.commandHistory) {
            while (this.commandHistory.size() == 0) {
                try {
                    this.commandHistory.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }

            if (this.commandHistory.size() > 0) {
                this.commandHistory.pop(); // This executes the command internally
            }
        }
    }

    // Method to stop the command executor thread gracefully
    public void shutdown() {
        running = false;
        if (commandExecutor != null && commandExecutor.isAlive()) {
            synchronized (this.commandHistory) {
                this.commandHistory.notify(); // Wake up the thread if it's waiting
            }
            try {
                commandExecutor.join(1000); // Wait for the thread to finish, with timeout
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public void finishAssembling(Player player) {
        playersFinishedAssembling++;
        if (playersFinishedAssembling == game.getNumberOfPlayers()) {
            game.finishAssembling();
            playersFinishedAssembling = 0; // Reset for the next round
        }
    }
}