package it.polimi.ingsw.is25am09.Client.ConnectionFactory;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import it.polimi.ingsw.is25am09.Client.ServerUpdateQueue;
import it.polimi.ingsw.is25am09.Socket.Client.SocketServerHandler;
import javafx.application.Platform;

import java.io.*;
import java.net.Socket;

public class SocketConnectionFactory implements ConnectionFactory {
    private final String host;
    private final int port;
    private SocketServerHandler serverHandler;
    private ServerUpdateQueue updateQueue;
    private Socket socket;
    private Thread listenerThread;

    public SocketConnectionFactory(String host, int port) {
        this.host = host;
        this.port = port;
    }

    @Override
    public void createConnection(GameGUI gameGUI) {
        // Initialize the update queue
        updateQueue = new ServerUpdateQueue(gameGUI);

        // Create connection in a background thread to not block JavaFX
        new Thread(() -> {
            try {
                socket = new Socket(host, port);

                BufferedReader input = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));
                BufferedWriter output = new BufferedWriter(
                        new OutputStreamWriter(socket.getOutputStream()));

                serverHandler = new SocketServerHandler(output);

                // Setup message listener
                listenerThread = setupMessageListener(input, updateQueue);

                // Initialize the game GUI with the server handler
                Platform.runLater(() -> gameGUI.initialize(serverHandler));

            } catch (IOException e) {
                Platform.runLater(() ->
                        gameGUI.reportError("Failed to connect to server: " + e.getMessage()));
            }
        }).start();
    }

    private Thread setupMessageListener(BufferedReader input, ServerUpdateQueue updateQueue) {
        Thread thread = new Thread(() -> {
            try {
                String line;
                while ((line = input.readLine()) != null) {
                    final String message = line;
                    switch (message) {
                        case "update" -> {
                            String update = input.readLine()
                                    .replaceAll("\\n\\r|\\n|\\r|\\r\\n", "");
                            // Enqueue the update instead of directly processing it
                            updateQueue.enqueueGameUpdate(update);
                        }
                        case "error" -> {
                            String error = input.readLine();
                            // Enqueue the error instead of directly processing it
                            updateQueue.enqueueError(error);
                        }
                        default -> System.err.println("[INVALID MESSAGE]: " + message);
                    }
                }
            } catch (IOException e) {
                // Enqueue an error about connection loss
                updateQueue.enqueueError("Lost connection to server: " + e.getMessage());
            }
        });
        thread.start();
        return thread;
    }

    @Override
    public ServerUpdateQueue getUpdateQueue() {
        return updateQueue;
    }

    @Override
    public void closeConnection() {
        if (updateQueue != null) {
            updateQueue.shutdown();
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
            System.err.println("Error closing socket: " + e.getMessage());
        }
    }

    /**
     * Gets the server handler for direct access if needed
     */
    public SocketServerHandler getServerHandler() {
        return serverHandler;
    }
}