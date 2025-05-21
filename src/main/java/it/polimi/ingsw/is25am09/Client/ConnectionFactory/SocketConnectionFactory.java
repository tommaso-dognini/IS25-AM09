package it.polimi.ingsw.is25am09.Client.ConnectionFactory;

import it.polimi.ingsw.is25am09.Client.GameCLI;
import it.polimi.ingsw.is25am09.Client.GameGUI;
import it.polimi.ingsw.is25am09.Client.ServerUpdateQueue;
import it.polimi.ingsw.is25am09.Client.UI;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Client.SocketServerHandler;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;
import javafx.application.Platform;

import javax.sound.midi.SysexMessage;
import java.io.*;
import java.net.Socket;

public class SocketConnectionFactory implements ConnectionFactory {
    private final String host;
    private final int port;
    private SocketServerHandler serverHandler;
    private ServerUpdateQueue updateQueue; // Only for GUI
    private Socket socket;
    private Thread listenerThread;

    private boolean lobbyMode = true;
    private String gameId;

    public SocketConnectionFactory(String host, int port) {
        this.host = host;
        this.port = port;
    }

    @Override
    public void createConnection(UI ui) {
        // Handle GUI and CLI differently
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

                // Setup message listener that uses the queue
                listenerThread = setupGuiMessageListener(input, updateQueue);

                // Initialize the GUI with this connection factory
                Platform.runLater(() -> gameGUI.initialize(this));

            } catch (IOException e) {
                Platform.runLater(() ->
                        gameGUI.reportError("Failed to connect to server: " + e.getMessage()));
            }
        }).start();
    }

    /**
     * Create connection for CLI without ServerUpdateQueue
     */
    private void createCLIConnection(GameCLI gameCLI) {
        new Thread(() -> {
            try {
                socket = new Socket(host, port);

                BufferedReader input = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));
                BufferedWriter output = new BufferedWriter(
                        new OutputStreamWriter(socket.getOutputStream()));

                serverHandler = new SocketServerHandler(output);

                // Setup message listener that directly forwards to CLI
                listenerThread = setupCliMessageListener(input, gameCLI);

                // Set the server and initialize CLI (similar to GUI flow)
                gameCLI.setServer(serverHandler);

                // ✅ FIX: Call initialize() instead of run() to match GUI flow
                gameCLI.initialize(this);

            } catch (IOException e) {
                gameCLI.reportError("Failed to connect to server: " + e.getMessage());
            }
        }).start();
    }

    /**
     * Setup message listener for GUI that uses ServerUpdateQueue
     */
    private Thread setupGuiMessageListener(BufferedReader input, ServerUpdateQueue updateQueue) {
        Thread thread = new Thread(() -> {
            try {
                String line;
                while ((line = input.readLine()) != null) {
                    final String message = line;
                    switch (message) {
                        case "update" -> {
                            String update = input.readLine()
                                    .replaceAll("\\n\\r|\\n|\\r|\\r\\n", "");
                            // Enqueue the update using ServerUpdateQueue
                            updateQueue.enqueueGameUpdate(update);
                        }
                        case "error" -> {
                            String error = input.readLine();
                            // Enqueue the error using ServerUpdateQueue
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

    /**
     * Setup message listener for CLI that directly forwards messages
     */
    /**
     * Setup message listener for CLI that handles lobby→game transition correctly
     */
    private Thread setupCliMessageListener(BufferedReader input, GameCLI gameCLI) {
        Thread thread = new Thread(() -> {
            System.out.println("[CLI LISTENER] Thread started for CLI");
            try {
                String line;
                int messageCount = 0;
                while ((line = input.readLine()) != null) {
                    messageCount++;
                    final String message = line.trim();

                    System.out.println("═══════════════════════════════════════════════════════");
                    System.out.println("║ [CLI MESSAGE #" + messageCount + "] RECEIVED: '" + message + "'");
                    System.out.println("║ Length: " + message.length() + " bytes");

                    switch (message) {
                        case "update" -> {
                            System.out.println("🟢 [CLI] DETECTED UPDATE MESSAGE");
                            String updateContent = input.readLine();
                            if (updateContent != null) {
                                updateContent = updateContent.replaceAll("\\n\\r|\\n|\\r|\\r\\n", "");
                                System.out.println("🟢 [CLI] Update JSON length: " + updateContent.length());
                                System.out.println("🟢 [CLI] Update JSON preview: " +
                                        (updateContent.length() > 150 ? updateContent.substring(0, 150) + "..." : updateContent));

                                try {
                                    // ✅ SEMPRE processa gli update - non filtrare qui
                                    gameCLI.showUpdate(updateContent);
                                    System.out.println("🟢 [CLI] Update processed successfully");
                                } catch (Exception e) {
                                    System.err.println("🔴 [CLI] Error processing update: " + e.getMessage());
                                    e.printStackTrace();
                                }
                            } else {
                                System.err.println("🔴 [CLI] Update header found but no JSON content!");
                            }
                        }
                        case "error" -> {
                            System.out.println("🔶 [CLI] DETECTED ERROR MESSAGE");
                            String errorContent = input.readLine();
                            if (errorContent != null) {
                                System.out.println("🔶 [CLI] Error content: " + errorContent);

                                // ✅ Check if it's lobby-style response or actual error
                                if (errorContent.startsWith("GAMES_LIST:") ||
                                        errorContent.startsWith("GAME_CREATED:") ||
                                        errorContent.startsWith("JOINED_GAME:")) {

                                    System.out.println("🔶 [CLI] Error content is lobby response - routing to reportError");
                                    gameCLI.reportError(errorContent);
                                } else if (errorContent.startsWith("{") && errorContent.endsWith("}")) {
                                    // È un JSON - processalo come update
                                    System.out.println("🔶 [CLI] Error content is JSON - processing as update");
                                    try {
                                        gameCLI.showUpdate(errorContent);
                                    } catch (Exception e) {
                                        System.err.println("🔴 [CLI] Error processing JSON in error message: " + e.getMessage());
                                        // Fallback: tratta come errore normale
                                        gameCLI.reportError(errorContent);
                                    }
                                } else {
                                    // È solo testo - processalo come errore normale
                                    System.out.println("🔶 [CLI] Error content is text - processing as error");
                                    gameCLI.reportError(errorContent);
                                }
                            } else {
                                System.err.println("🔴 [CLI] Error header found but no content!");
                            }
                        }
                        default -> {
                            System.err.println("🔴 [CLI - UNRECOGNIZED]: '" + message + "' (length: " + message.length() + ")");
                            // Stampa i primi caratteri per debug
                            System.out.print("🔴 [CLI] Raw bytes: ");
                            for (int i = 0; i < Math.min(message.length(), 20); i++) {
                                System.out.print((int)message.charAt(i) + " ");
                            }
                            System.out.println();
                        }
                    }
                    System.out.println("═══════════════════════════════════════════════════════");
                }
                System.out.println("[CLI LISTENER] Input stream closed - exiting listener");
            } catch (IOException e) {
                System.err.println("[CLI LISTENER] IOException: " + e.getMessage());
                e.printStackTrace();
                gameCLI.reportError("Lost connection to server: " + e.getMessage());
            } catch (Exception e) {
                System.err.println("[CLI LISTENER] Unexpected exception: " + e.getMessage());
                e.printStackTrace();
            }
        });

        thread.setName("CLI-MessageListener");
        thread.setDaemon(false);
        thread.start();
        System.out.println("[CLI LISTENER] Thread started with name: " + thread.getName());
        return thread;
    }

    @Override
    public ServerUpdateQueue getUpdateQueue() {
        return updateQueue; // Will be null for CLI, but that's expected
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

    @Override
    public VirtualServer createMessageSender() {
        return this.serverHandler;
    }

    public void setLobbyMode(boolean lobbyMode) {
        this.lobbyMode = lobbyMode;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
        this.lobbyMode = false;
    }
}