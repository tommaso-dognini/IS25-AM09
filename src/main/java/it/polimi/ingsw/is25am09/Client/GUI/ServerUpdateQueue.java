package it.polimi.ingsw.is25am09.Client.GUI;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * The type Server update queue.
 */
public class ServerUpdateQueue {
    private final BlockingQueue<ServerUpdate> updateQueue;
    private final AtomicBoolean running;
    private final Thread processingThread;
    private final GameGUI gameGUI;

    /**
     * The type Server update.
     */
    public abstract static class ServerUpdate {
        /**
         * Process.
         *
         * @param gameGUI the game gui
         */
        public abstract void process(GameGUI gameGUI);

        /**
         * Gets processing delay.
         *
         * @param gameGUI the game gui
         * @return the processing delay
         */
        public abstract long getProcessingDelay(GameGUI gameGUI);
    }

    /**
     * The type Game update message.
     */
    public static class GameUpdateMessage extends ServerUpdate {
        private final String jsonMessage;

        /**
         * Instantiates a new Game update message.
         *
         * @param jsonMessage the json message
         */
        public GameUpdateMessage(String jsonMessage) {
            this.jsonMessage = jsonMessage;
        }

        /**
         * Gets json message.
         *
         * @return the json message
         */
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
            } else if (isFireOrEnginePowerMessage()){
                return 2000;
            } else if (isSpecialCard()) {
                return 3000;
            } else if (isHittingMessage()) {
                // Messaggio di hitting - aspettiamo 4 secondi per ogni messaggio
                return 3000;
            } else if (isDrawnCardMessage(gameGUI)) {
                return 4000;
            } else if (isStateChangeMessage()) {
                return 0;
            } else if (isInSpecialState(gameGUI)) {
                return 500;
            }else {
                return 50;
            }
        }

        private boolean isFireOrEnginePowerMessage() {
            return jsonMessage.contains("fire power") || jsonMessage.contains("engine power");
        }

        private boolean isHittingMessage() {
            if (jsonMessage.contains("will hit")) {
                return true;
            }
            return false;
        }

        private boolean isDrawnCardMessage(GameGUI gameGUI) {
            if (gameGUI.getCurrentState().equals("DRAWING") && jsonMessage.contains("TURN")) {
                return true;
            }
            return false;
        }


        private boolean isInSpecialState(GameGUI gameGUI) {
            String currentState = gameGUI.getCurrentState();
            return "ACTIVATE".equals(currentState) ||
                    "TURN".equals(currentState) ||
                    "REWARD".equals(currentState);
        }

        /**
         * Is countdown message boolean.
         *
         * @return the boolean
         */
        public boolean isCountdownMessage() {
            return jsonMessage.contains("seconds left to start") ||
                    jsonMessage.contains("Waiting for players");
        }

        /**
         * Is special card boolean.
         *
         * @return the boolean
         */
        public boolean isSpecialCard() {
            return jsonMessage.toLowerCase().contains("applying epidemy") ||
                    jsonMessage.toLowerCase().contains("stardust effect") ||
                    jsonMessage.toLowerCase().contains("no double cannon") ||
                    jsonMessage.toLowerCase().contains("no double engine");
        }

        /**
         * Is state change message boolean.
         *
         * @return the boolean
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
    }

    /**
     * The type Error message.
     */
    public static class ErrorMessage extends ServerUpdate {
        private final String errorMessage;

        /**
         * Instantiates a new Error message.
         *
         * @param errorMessage the error message
         */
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
     * Instantiates a new Server update queue.
     *
     * @param gameGUI the game gui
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
     * Enqueue update.
     *
     * @param update the update
     */
    public void enqueueUpdate(ServerUpdate update) {
        updateQueue.add(update);
    }

    /**
     * Enqueue game update.
     *
     * @param jsonMessage the json message
     */
    public void enqueueGameUpdate(String jsonMessage) {
        enqueueUpdate(new GameUpdateMessage(jsonMessage));
    }

    /**
     * Enqueue error.
     *
     * @param errorMessage the error message
     */
    public void enqueueError(String errorMessage) {
        enqueueUpdate(new ErrorMessage(errorMessage));
    }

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
     * Gets queue size.
     *
     * @return the queue size
     */
    public int getQueueSize() {
        return updateQueue.size();
    }

    /**
     * Shutdown.
     */
    public void shutdown() {
        running.set(false);
        processingThread.interrupt();
    }
}