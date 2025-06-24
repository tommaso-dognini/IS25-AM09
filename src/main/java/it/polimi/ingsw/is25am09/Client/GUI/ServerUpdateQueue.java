package it.polimi.ingsw.is25am09.Client.GUI;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class ServerUpdateQueue {
    private final BlockingQueue<ServerUpdate> updateQueue;
    private final AtomicBoolean running;
    private final Thread processingThread;
    private final GameGUI gameGUI;

    public abstract static class ServerUpdate {
        public abstract void process(GameGUI gameGUI);

        public abstract long getProcessingDelay(GameGUI gameGUI);
    }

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

        public boolean isCountdownMessage() {
            return jsonMessage.contains("seconds left to start") ||
                    jsonMessage.contains("Waiting for players");
        }

        public boolean isSpecialCard() {
            return jsonMessage.toLowerCase().contains("applying epidemy") ||
                    jsonMessage.toLowerCase().contains("stardust effect") ||
                    jsonMessage.toLowerCase().contains("no double cannon") ||
                    jsonMessage.toLowerCase().contains("no double engine");
        }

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

    public ServerUpdateQueue(GameGUI gameGUI) {
        this.updateQueue = new LinkedBlockingQueue<>();
        this.running = new AtomicBoolean(true);
        this.gameGUI = gameGUI;

        this.processingThread = new Thread(this::processUpdates);
        this.processingThread.setDaemon(true);
        this.processingThread.start();
    }

    public void enqueueUpdate(ServerUpdate update) {
        updateQueue.add(update);
    }

    public void enqueueGameUpdate(String jsonMessage) {
        enqueueUpdate(new GameUpdateMessage(jsonMessage));
    }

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

    public int getQueueSize() {
        return updateQueue.size();
    }

    public void shutdown() {
        running.set(false);
        processingThread.interrupt();
    }
}