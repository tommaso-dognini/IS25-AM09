package it.polimi.ingsw.is25am09.Client.TUI;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * The type Server update listener.
 */
public class ServerUpdateListener {
    private final BlockingQueue<ServerUpdate> updateQueue;
    private final AtomicBoolean running;
    private final Thread processingThread;
    private final GameTUI gameCLI;

    /**
     * The type Server update.
     */
    public abstract static class ServerUpdate {
        /**
         * Process.
         *
         * @param gameCLI the game cli
         */
        public abstract void process(GameTUI gameCLI);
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
        public void process(GameTUI gameCLI) {
            gameCLI.showUpdate(jsonMessage);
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
        public void process(GameTUI gameCLI) {
            gameCLI.reportError(errorMessage);
        }
    }

    /**
     * Instantiates a new Server update listener.
     *
     * @param gameCLI the game cli
     */
    public ServerUpdateListener(GameTUI gameCLI) {
        this.updateQueue = new LinkedBlockingQueue<>();
        this.running = new AtomicBoolean(true);
        this.gameCLI = gameCLI;

        this.processingThread = new Thread(this::processUpdates);
        this.processingThread.setDaemon(true);
        this.processingThread.setName("CLI-UpdateProcessor");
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