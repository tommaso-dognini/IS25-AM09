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

        /**
         * Get the processing delay for this type of update
         * @param gameGUI Current game GUI to check state
         * @return delay in milliseconds
         */
        public abstract long getProcessingDelay(GameGUI gameGUI);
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

        @Override
        public long getProcessingDelay(GameGUI gameGUI) {
            if (isCountdownMessage()) {
                // Messaggio di countdown - aspettiamo 1 secondo per ogni messaggio
                return 1000;
            }  else if (isSpecialCard()) {
                return 3000;
            } else if (isMeteorCard()) {
                return 1500;
            } else if (isStateChangeMessage()) {
                return 0;
            } else if (isInSpecialState(gameGUI)) {
            return 500;
            }else {
                return 50;
            }
        }


        private boolean isInSpecialState(GameGUI gameGUI) {
            String currentState = gameGUI.getCurrentState();
            return "ACTIVATE".equals(currentState) ||
                    "TURN".equals(currentState) ||
                    "REWARD".equals(currentState);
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
         * Verifica se questo messaggio è un messaggio di tipo countdown
         * @return true se è una carta speciale, false altrimenti
         */
        public boolean isSpecialCard() {
            return jsonMessage.toLowerCase().contains("applying epidemy") ||
                    jsonMessage.toLowerCase().contains("stardust effect") ||
                    jsonMessage.toLowerCase().contains("no double cannon") ||
                    jsonMessage.toLowerCase().contains("no double engine");
        }

        /**
         * Verifica se questo messaggio causa un cambio di state/view
         * @return true se causa un cambio di vista, false altrimenti
         */
        public boolean isStateChangeMessage() {
            return jsonMessage.contains("\"action\":\"stateUpdate\"") ||
                    jsonMessage.contains("SHIP_BOARD_INIT") ||
                    jsonMessage.contains("ASSEMBLING_BOARD_UPDATE") ||
                    jsonMessage.contains("POSITIONS_UPDATED") ||
                    jsonMessage.contains("UPDATE_POSITIONS") ||
                    jsonMessage.contains("SHIP_BOARD_UPDATE") ||
                    jsonMessage.contains("OTHER_PLAYER_UPDATED_SHIPBOARD");

        }

        public boolean isMeteorCard() {
            return jsonMessage.toLowerCase().contains("meteorite");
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

        @Override
        public long getProcessingDelay(GameGUI gameGUI) {
            // Error messages hanno un delay breve
            return 50;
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
                    // Process the update on the JavaFX thread to ensure thread safety
                    javafx.application.Platform.runLater(() -> update.process(gameGUI));

                    // POLIMORFISMO! Ogni update sa quanto aspettare
                    long delay = update.getProcessingDelay(gameGUI);
                    Thread.sleep(delay);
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