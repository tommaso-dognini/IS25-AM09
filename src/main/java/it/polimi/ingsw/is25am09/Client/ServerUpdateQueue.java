package it.polimi.ingsw.is25am09.Client;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * A queue for processing incoming server updates/messages in order.
 * This class ensures that updates from the server are processed sequentially,
 * regardless of the connection type (Socket, RMI, etc.)
 */
public class ServerUpdateQueue {
    private final BlockingQueue<ServerUpdate> updateQueue;
    private final AtomicBoolean running;
    private final Thread processingThread;
    private final GameGUI gameGUI;

    /**
     * Abstract class representing an update from the server
     */
    public abstract static class ServerUpdate {
        /**
         * Process the update, updating the game state
         *
         * @param gameGUI The GameGUI to update
         */
        public abstract void process(GameGUI gameGUI);
    }

    /**
     * A game state update from the server
     */
    /**
     * A game state update from the server
     */
    public static class GameUpdateMessage extends ServerUpdate {
        private final String jsonMessage;

        public GameUpdateMessage(String jsonMessage) {
            this.jsonMessage = jsonMessage;
        }

        public String getJsonMessage() {
            return jsonMessage;
        }

        @Override
        public void process(GameGUI gameGUI) {
            gameGUI.showUpdate(jsonMessage);
        }

        /**
         * Verifica se questo messaggio è un messaggio di tipo countdown
         * @return true se è un messaggio di countdown, false altrimenti
         */
        public boolean isCountdownMessage() {
            return jsonMessage.contains("seconds left to start") ||
                    jsonMessage.contains("Waiting for players");
        }

        /**
         * Verifica se questo messaggio causa un cambio di state/view
         * @return true se causa un cambio di vista, false altrimenti
         */
        public boolean isStateChangeMessage() {
            return jsonMessage.contains("\"action\":\"stateUpdate\"") ||
                    jsonMessage.contains("SHIP_BOARD_INIT") ||
                    jsonMessage.contains("ASSEMBLING_BOARD_UPDATE");
        }
    }

    /**
     * An error message from the server
     */
    public static class ErrorMessage extends ServerUpdate {
        private final String errorMessage;

        public ErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }

        @Override
        public void process(GameGUI gameGUI) {
            gameGUI.reportError(errorMessage);
        }
    }

    /**
     * Creates a new ServerUpdateQueue
     *
     * @param gameGUI The GameGUI to update with server messages
     */
    public ServerUpdateQueue(GameGUI gameGUI) {
        this.updateQueue = new LinkedBlockingQueue<>();
        this.running = new AtomicBoolean(true);
        this.gameGUI = gameGUI;

        this.processingThread = new Thread(this::processUpdates);
        this.processingThread.setDaemon(true);
        this.processingThread.start();
    }

    /**
     * Adds a server update to the queue
     *
     * @param update Update to add
     */
    public void enqueueUpdate(ServerUpdate update) {
        updateQueue.add(update);
    }

    /**
     * Enqueues a game update message from a JSON string
     *
     * @param jsonMessage The JSON message from the server
     */
    public void enqueueGameUpdate(String jsonMessage) {
        enqueueUpdate(new GameUpdateMessage(jsonMessage));
    }

    /**
     * Enqueues an error message
     *
     * @param errorMessage The error message from the server
     */
    public void enqueueError(String errorMessage) {
        enqueueUpdate(new ErrorMessage(errorMessage));
    }

    /**
     * Main processing loop that processes updates in order
     */
// Modifica migliorata al metodo processUpdates() in ServerUpdateQueue

    private void processUpdates() {
        while (running.get()) {
            try {
                // Poll with timeout to allow thread to exit if commanded
                ServerUpdate update = updateQueue.poll(100, TimeUnit.MILLISECONDS);
                if (update != null) {
                    // Se l'update è un GameUpdateMessage, controlliamo il tipo di messaggio
                    if (update instanceof GameUpdateMessage) {
                        GameUpdateMessage gameUpdate = (GameUpdateMessage) update;

                        // Process the update on the JavaFX thread to ensure thread safety
                        javafx.application.Platform.runLater(() -> update.process(gameGUI));

                        // Aggiungiamo ritardi diversi in base al tipo di messaggio
                        if (gameUpdate.isCountdownMessage()) {
                            // Messaggio di countdown - aspettiamo 1 secondo per ogni messaggio
                            // in modo che siano sincronizzati con il countdown reale
                            Thread.sleep(1000);
                        } else if (gameUpdate.isStateChangeMessage()) {
                            // Messaggio che cambia stato - aspettiamo un po' più a lungo
                            // per dare il tempo di vedere i messaggi precedenti
                            Thread.sleep(500);
                        } else if (gameGUI.getCurrentState().equals("ACTIVATE") || gameGUI.getCurrentState().equals("TURN") || gameGUI.getCurrentState().equals("REWARD")) {
                            Thread.sleep(1500);
                        }
                        else {
                            // Altri messaggi - ritardo breve
                            Thread.sleep(1500);
                        }
                    } else {
                        // Per ErrorMessage o altri tipi di update
                        javafx.application.Platform.runLater(() -> update.process(gameGUI));
                        Thread.sleep(50);
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                System.err.println("Error processing server update: " + e.getMessage());
            }
        }
    }

    /**
     * Gets the number of updates waiting in the queue
     *
     * @return Number of updates in the queue
     */
    public int getQueueSize() {
        return updateQueue.size();
    }

    /**
     * Stops the update processing thread
     */
    public void shutdown() {
        running.set(false);
        processingThread.interrupt();
    }
}