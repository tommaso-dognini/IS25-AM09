package it.polimi.ingsw.is25am09.Client.ConnectionFactory;

import it.polimi.ingsw.is25am09.Client.GameCLI;
import it.polimi.ingsw.is25am09.Client.GameGUI;
import it.polimi.ingsw.is25am09.Client.ServerUpdateListener;
import it.polimi.ingsw.is25am09.Client.ServerUpdateQueue;
import it.polimi.ingsw.is25am09.Client.UI;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Client.SocketServerHandler;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;
import javafx.application.Platform;

import java.io.*;
import java.net.Socket;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Socket implementation of ConnectionFactory that provides similar functionality
 * for both GUI and CLI by using a queue-based approach for both
 */
public class SocketConnectionFactory implements ConnectionFactory {
    private final String host;
    private final int port;
    private SocketServerHandler serverHandler;

    // Queue managers for both UI types
    private ServerUpdateQueue guiUpdateQueue; // For GUI
    private ServerUpdateListener cliUpdateListener; // For CLI

    private Socket socket;
    private Thread listenerThread;

    private boolean lobbyMode = true;
    private String gameId;

    private static final long HEARTBEAT_INTERVAL_MS = 15000; // Invia heartbeat ogni 15 secondi
    private ScheduledExecutorService heartbeatSender;
    private final AtomicBoolean isConnected = new AtomicBoolean(false);

    public SocketConnectionFactory(String host, int port) {
        this.host = host;
        this.port = port;
    }

    @Override
    public void createConnection(UI ui) {
        // Handle GUI and CLI differently but with similar pattern
        if (ui instanceof GameGUI) {
            createGUIConnection((GameGUI) ui);
        } else if (ui instanceof GameCLI) {
            createCLIConnection((GameCLI) ui);
        }
    }

    /**
     * Create connection for GUI using ServerUpdateQueue
     */
    private void createGUIConnection(GameGUI gameGUI) {
        // Initialize the update queue for GUI
        guiUpdateQueue = new ServerUpdateQueue(gameGUI);

        // Create connection in a background thread to not block JavaFX
        new Thread(() -> {
            try {
                socket = new Socket(host, port);
                isConnected.set(true);

                BufferedReader input = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));
                BufferedWriter output = new BufferedWriter(
                        new OutputStreamWriter(socket.getOutputStream()));

                serverHandler = new SocketServerHandler(output);

                startHeartbeatSender(output);

                // Setup message listener that uses the queue
                listenerThread = setupMessageListener(input,
                        (msg) -> guiUpdateQueue.enqueueGameUpdate(msg),
                        (err) -> guiUpdateQueue.enqueueError(err));

                // Initialize the GUI with this connection factory
                Platform.runLater(() -> gameGUI.initialize(this));

            } catch (IOException e) {
                isConnected.set(false);
                Platform.runLater(() ->
                        gameGUI.reportError("Failed to connect to server: " + e.getMessage()));
            }
        }).start();
    }

    /**
     * Create connection for CLI using ServerUpdateListener
     */
    private void createCLIConnection(GameCLI gameCLI) {
        new Thread(() -> {
            try {
                socket = new Socket(host, port);
                isConnected.set(true);

                BufferedReader input = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));
                BufferedWriter output = new BufferedWriter(
                        new OutputStreamWriter(socket.getOutputStream()));

                serverHandler = new SocketServerHandler(output);

                // Create the CLI update listener (works like ServerUpdateQueue)
                cliUpdateListener = new ServerUpdateListener(gameCLI);

                startHeartbeatSender(output);

                // Setup message listener using the same pattern as GUI
                listenerThread = setupMessageListener(input,
                        (msg) -> cliUpdateListener.enqueueGameUpdate(msg),
                        (err) -> cliUpdateListener.enqueueError(err));

                // Set the server and initialize CLI
                gameCLI.setServer(serverHandler);
                gameCLI.initialize(this);

            } catch (IOException e) {
                isConnected.set(false);
                gameCLI.reportError("Failed to connect to server: " + e.getMessage());
            }
        }).start();
    }

    private void startHeartbeatSender(BufferedWriter output) {
        heartbeatSender = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "HeartbeatSender");
            t.setDaemon(true);
            return t;
        });

        heartbeatSender.scheduleAtFixedRate(() -> {
            if (!isConnected.get()) {
                return;
            }

            try {
                output.write("heartbeat\n");
                output.flush();
            } catch (IOException e) {
                System.err.println("Failed to send heartbeat: " + e.getMessage());
                isConnected.set(false);
                // La connessione è persa, il listener thread se ne accorgerà
            }
        }, HEARTBEAT_INTERVAL_MS, HEARTBEAT_INTERVAL_MS, TimeUnit.MILLISECONDS);
    }

    /**
     * Setup message listener that can be used by both GUI and CLI
     * Takes callback functions for handling updates and errors
     */
    private Thread setupMessageListener(BufferedReader input,
                                        MessageHandler updateHandler,
                                        MessageHandler errorHandler) {
        Thread thread = new Thread(() -> {
            try {
                String line;
                int messageCount = 0;
                while ((line = input.readLine()) != null) {
                    messageCount++;
                    final String message = line.trim();

                    switch (message) {
                        case "heartbeat_ack" -> {
                            // Heartbeat ack ricevuto, connessione OK
                            // Non fare nulla, serve solo a mantenere viva la connessione
                        }
                        case "update" -> {
                            String updateContent = input.readLine();
                            if (updateContent != null) {
                                updateContent = updateContent.replaceAll("\\n\\r|\\n|\\r|\\r\\n", "");

                                // Forward to appropriate handler
                                updateHandler.handleMessage(updateContent);
                            }
                        }
                        case "error" -> {
                            String errorContent = input.readLine();
                            if (errorContent != null) {

                                // Forward to appropriate handler
                                errorHandler.handleMessage(errorContent);
                            }
                        }
                    }
                }
            } catch (IOException e) {
                if (isConnected.get()) {
                    e.printStackTrace();
                    errorHandler.handleMessage("Lost connection to server: " + e.getMessage());
                }
            } finally {
                isConnected.set(false);
            }
        });

        thread.setName("Socket-MessageListener");
        thread.setDaemon(false);
        thread.start();
        return thread;
    }

    @Override
    public ServerUpdateQueue getUpdateQueue() {
        return guiUpdateQueue; // Will be null for CLI
    }

    @Override
    public void closeConnection() {
        isConnected.set(false);
        // Ferma l'invio del heartbeat
        if (heartbeatSender != null && !heartbeatSender.isShutdown()) {
            heartbeatSender.shutdown();
            try {
                if (!heartbeatSender.awaitTermination(1, TimeUnit.SECONDS)) {
                    heartbeatSender.shutdownNow();
                }
            } catch (InterruptedException e) {
                heartbeatSender.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        if (guiUpdateQueue != null) {
            guiUpdateQueue.shutdown();
        }

        if (cliUpdateListener != null) {
            cliUpdateListener.shutdown();
        }

        if (listenerThread != null && listenerThread.isAlive()) {
            listenerThread.interrupt();
        }

        // Close the socket
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
        }
    }

    @Override
    public VirtualServer createMessageSender() {
        return serverHandler;
    }

    public void setLobbyMode(boolean lobbyMode) {
        this.lobbyMode = lobbyMode;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
        this.lobbyMode = false;
    }

    /**
     * Callback interface for handling socket messages
     */
    @FunctionalInterface
    private interface MessageHandler {
        void handleMessage(String message);
    }
}