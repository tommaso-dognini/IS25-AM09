package it.polimi.ingsw.is25am09.Controller;
import com.fasterxml.jackson.databind.JsonNode;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.HourGlass;
import it.polimi.ingsw.is25am09.Model.Player.Player;

public class Controller {
    private GameInterface game;
    private final CommandHistory commandHistory;
    private Thread commandExecutor;
    private volatile boolean running;
    private int playersFinishedAssembling;

    private static final int HOURGLASS_TIME = 60; // 60 seconds
    private static final int LOBBY_TIME = 20; // 20 seconds

    public Controller(GameInterface game) {
        this.game = game;
        this.commandHistory = new CommandHistory();
        this.commandExecutor = null;
        this.running = true;
        this.playersFinishedAssembling = 0;
    }

    public void createAndAddToPileCommand(JsonNode data) {
        Command command = CommandFactory.createCommand(data, this.game);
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

    public static void startHourGlassTimer(HourGlass timer){
        Thread timerThread = new Thread(() -> {
            try {
                Thread.sleep(HOURGLASS_TIME * 1000); // 60 seconds
                timer.setExpired(true);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Stopped timer");
            }
        });
        timerThread.setDaemon(true); // Set as daemon thread
        timerThread.start();
    }

    static void startWaitingTimer(GameInterface game) {
        Thread waitingThread = new Thread(() -> {
            try {
                Thread.sleep(LOBBY_TIME * 1000);
                try {
                    game.startGame();
                } catch (Exception e) {
                    System.out.println("Error starting game: " + e.getMessage());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Stopped timer");
            }
        });
        waitingThread.setDaemon(true); // Set as daemon thread
        waitingThread.start();
    }

    public void finishAssembling(Player player) {
        playersFinishedAssembling++;
        if (playersFinishedAssembling == game.getNumberOfPlayers()) {
            game.finishAssembling();
            playersFinishedAssembling = 0; // Reset for the next round
        }
    }
}