package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualView;
import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Controller.CommandFactory;
import it.polimi.ingsw.is25am09.Controller.CommandHistory;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.Server.GameManager;

public class GameController {
    private final GameInterface game;
    private String gameId;
    private final GameManager gameManager;
    private final CommandHistory commandHistory;
    private Thread commandExecutor;
    private volatile boolean running;

    // RIMUOVERE SINGLETON PATTERN
    // private static GameController instance;
    // public static synchronized GameController getInstance() { ... }

    public GameController(String gameId, GameManager gameManager) {
        this.gameId = gameId;
        this.gameManager = gameManager;
        this.game = new Game(this.gameId, this.gameManager);
        this.commandHistory = new CommandHistory();
        this.commandExecutor = null;
        this.running = true;
    }

    // NUOVO: Metodo per ottenere il game (per GameManager)
    public GameInterface getGame() {
        return this.game;
    }

    public void createAndAddToPileCommand(GameMessage message) {
        Command command = CommandFactory.createCommand(message, this.game, this);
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
                this.commandHistory.pop();
            }
        }
    }

    public void shutdown() {
        running = false;
        if (commandExecutor != null && commandExecutor.isAlive()) {
            synchronized (this.commandHistory) {
                this.commandHistory.notify();
            }
            try {
                commandExecutor.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public void associateConnectionWithPlayer(String playerName, VirtualView connection) {
        game.getObserverManager().addConnection(connection, playerName);
    }
}
