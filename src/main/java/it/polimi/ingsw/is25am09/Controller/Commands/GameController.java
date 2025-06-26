package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualView;
import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Controller.CommandFactory;
import it.polimi.ingsw.is25am09.Controller.CommandHistory;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Server.GameManager;

import java.io.Serializable;

/**
 * The type Game controller.
 */
public class GameController implements Serializable {
    private final GameInterface game;
    private String gameId;
    private final GameManager gameManager;
    private final CommandHistory commandHistory;
    private transient Thread commandExecutor;
    private volatile boolean running;
    private final int gameLevel;

    // RIMUOVERE SINGLETON PATTERN
    // private static GameController instance;
    // public static synchronized GameController getInstance() { ... }

    /**
     * Instantiates a new Game controller.
     *
     * @param gameId      the game id
     * @param gameManager the game manager
     * @param gameLevel   the game level
     */
    public GameController(String gameId, GameManager gameManager, int gameLevel) {
        this.gameId = gameId;
        this.gameManager = gameManager;
        this.gameLevel = gameLevel;
        this.game = new Game(this.gameId, this.gameManager, gameLevel);
        this.commandHistory = new CommandHistory();
        this.commandExecutor = null;
        this.running = true;
    }

    /**
     * Gets game.
     *
     * @return the game
     */
// NUOVO: Metodo per ottenere il game (per GameManager)
    public GameInterface getGame() {
        return this.game;
    }

    /**
     * Create and add to pile command.
     *
     * @param message the message
     */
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

    /**
     * Shutdown.
     */
    public void shutdown() {
        System.out.println("Shutting down GameController for game: " + gameId);

        // 1. Ferma l'esecuzione dei comandi
        running = false;

        // 2. Ferma il command executor thread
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

        // 3. Shutdown del Game (ferma tutti i timer e cleanup)
        if (game instanceof Game) {
            ((Game) game).shutdownGame();
        }

        // 4. Notifica tutti i player che il gioco si sta chiudendo
        try {
            if (game.getObserverManager() != null) {
                game.getObserverManager().notifyGameShutdown();
            }
        } catch (Exception e) {
            System.err.println("Error notifying players during shutdown: " + e.getMessage());
        }

        System.out.println("GameController shutdown complete for game: " + gameId);
    }

    /**
     * Add pending connection.
     *
     * @param playerName the player name
     * @param connection the connection
     */
    public void addPendingConnection(String playerName, VirtualView connection) {
        game.getObserverManager().addPendingConnection(playerName, connection);
    }
}
