package it.polimi.ingsw.is25am09.Client;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Una versione semplificata di ServerUpdateQueue per la CLI
 * Processa i messaggi in modo simile alla GUI ma senza i ritardi
 */
public class ServerUpdateListener {
    private final BlockingQueue<ServerUpdate> updateQueue;
    private final AtomicBoolean running;
    private final Thread processingThread;
    private final GameCLI gameCLI;

    /**
     * Abstract class representing an update from the server
     */
    public abstract static class ServerUpdate {
        /**
         * Process the update, updating the game state
         *
         * @param gameCLI The GameCLI to update
         */
        public abstract void process(GameCLI gameCLI);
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
        public void process(GameCLI gameCLI) {
            gameCLI.showUpdate(jsonMessage);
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
        public void process(GameCLI gameCLI) {
            gameCLI.reportError(errorMessage);
        }
    }

    /**
     * Creates a new ServerUpdateListener
     *
     * @param gameCLI The GameCLI to update with server messages
     */
    public ServerUpdateListener(GameCLI gameCLI) {
        this.updateQueue = new LinkedBlockingQueue<>();
        this.running = new AtomicBoolean(true);
        this.gameCLI = gameCLI;

        this.processingThread = new Thread(this::processUpdates);
        this.processingThread.setDaemon(true);
        this.processingThread.setName("CLI-UpdateProcessor");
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
    private void processUpdates() {
        while (running.get()) {
            try {
                // Poll with timeout to allow thread to exit if commanded
                ServerUpdate update = updateQueue.poll(100, TimeUnit.MILLISECONDS);
                if (update != null) {
                    // Process the update
                    update.process(gameCLI);

                    // Piccolo ritardo per evitare problemi di race condition
                    Thread.sleep(10);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                e.printStackTrace();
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