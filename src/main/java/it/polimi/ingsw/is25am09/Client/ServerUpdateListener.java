package it.polimi.ingsw.is25am09.Client;

import it.polimi.ingsw.is25am09.Client.TUI.GameTUI;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class ServerUpdateListener {
    private final BlockingQueue<ServerUpdate> updateQueue;
    private final AtomicBoolean running;
    private final Thread processingThread;
    private final GameTUI gameCLI;

    public abstract static class ServerUpdate {
        public abstract void process(GameTUI gameCLI);
    }

    public static class GameUpdateMessage extends ServerUpdate {
        private final String jsonMessage;

        public GameUpdateMessage(String jsonMessage) {
            this.jsonMessage = jsonMessage;
        }

        public String getJsonMessage() {
            return jsonMessage;
        }

        @Override
        public void process(GameTUI gameCLI) {
            gameCLI.showUpdate(jsonMessage);
        }
    }

    public static class ErrorMessage extends ServerUpdate {
        private final String errorMessage;

        public ErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }

        @Override
        public void process(GameTUI gameCLI) {
            gameCLI.reportError(errorMessage);
        }
    }

    public ServerUpdateListener(GameTUI gameCLI) {
        this.updateQueue = new LinkedBlockingQueue<>();
        this.running = new AtomicBoolean(true);
        this.gameCLI = gameCLI;

        this.processingThread = new Thread(this::processUpdates);
        this.processingThread.setDaemon(true);
        this.processingThread.setName("CLI-UpdateProcessor");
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

    public int getQueueSize() {
        return updateQueue.size();
    }

    public void shutdown() {
        running.set(false);
        processingThread.interrupt();
    }
}