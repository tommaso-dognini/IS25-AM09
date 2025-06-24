package it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Server;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.Serializer;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualView;
import it.polimi.ingsw.is25am09.Controller.Commands.GameController;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Server.GameManager;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.SocketException;
import java.rmi.RemoteException;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * The type Socket client handler.
 */
public class SocketClientHandler implements VirtualViewSocket {
    /**
     * The Serializer.
     */
    final Serializer serializer;
    /**
     * The Server.
     */
    final SocketServer server;
    /**
     * The Input.
     */
    final BufferedReader input;
    /**
     * The Output.
     */
    final PrintWriter output;
    /**
     * The Game manager.
     */
    final GameManager gameManager;
    /**
     * The Connection id.
     */
    final String connectionId;

    private String playerName = null;
    private String currentGameId = null;
    private boolean inLobby = true;
    private boolean pendingGameJoin = false;

    // Heartbeat system
    private static final long HEARTBEAT_TIMEOUT_MS = 30000; // 30 secondi
    private static final long HEARTBEAT_CHECK_INTERVAL_MS = 10000; // Controlla ogni 10 secondi

    private final AtomicLong lastMessageTime = new AtomicLong(System.currentTimeMillis());
    private final AtomicBoolean isRunning = new AtomicBoolean(true);
    private final transient ScheduledExecutorService heartbeatExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "Socket-Heartbeat");
        t.setDaemon(true);
        return t;
    });

    /**
     * Instantiates a new Socket client handler.
     *
     * @param serializer   the serializer
     * @param server       the server
     * @param input        the input
     * @param output       the output
     * @param gameManager  the game manager
     * @param connectionId the connection id
     */
    public SocketClientHandler(Serializer serializer, SocketServer server,
                               BufferedReader input, PrintWriter output,
                               GameManager gameManager, String connectionId) {
        this.serializer = serializer;
        this.server = server;
        this.input = input;
        this.output = output;
        this.gameManager = gameManager;
        this.connectionId = connectionId;

        // Avvia il monitor del heartbeat
        startHeartbeatMonitor();
    }

    private void startHeartbeatMonitor() {
        heartbeatExecutor.scheduleAtFixedRate(() -> {
            if (!isRunning.get()) {
                return;
            }

            long timeSinceLastMessage = System.currentTimeMillis() - lastMessageTime.get();

            if (timeSinceLastMessage > HEARTBEAT_TIMEOUT_MS) {
                System.out.println("Heartbeat timeout for connection " + connectionId +
                        " (last message " + timeSinceLastMessage + "ms ago)");

                // Forza la chiusura della connessione
                forceDisconnect("Heartbeat timeout");
            }
        }, HEARTBEAT_CHECK_INTERVAL_MS, HEARTBEAT_CHECK_INTERVAL_MS, TimeUnit.MILLISECONDS);
    }

    @Override
    public void ping() throws RemoteException {
        // non faccio nulla, Ping socket gestito in connection factory e socket client handler
    }

    private void forceDisconnect(String reason) {
        System.out.println("Forcing disconnect for " + connectionId + ": " + reason);
        isRunning.set(false);

        try {
            // Chiudi gli stream per forzare l'uscita dal loop di lettura
            if (input != null) {
                input.close();
            }
            if (output != null) {
                output.close();
            }
        } catch (IOException e) {
            System.err.println("Error closing streams for " + connectionId + ": " + e.getMessage());
        }
    }

    /**
     * Run virtual view.
     *
     * @throws IOException the io exception
     */
    public void runVirtualView() throws IOException {
        String line;
        try {
            while (isRunning.get() && (line = input.readLine()) != null) {
                // Aggiorna il timestamp dell'ultimo messaggio ricevuto
                lastMessageTime.set(System.currentTimeMillis());

                System.out.println("Received message from " + connectionId + ": " + line);

                // Gestisci i messaggi di heartbeat
                if ("heartbeat".equals(line.trim())) {
                    handleHeartbeat();
                    continue;
                }

                GameMessage message = serializer.deserializeMessage(line);

                if (inLobby) {
                    handleLobbyMessage(message);
                } else {
                    handleGameMessage(message);
                }
            }
        } catch (SocketException e) {
            System.out.println("Socket connection lost for " + connectionId + ": " + e.getMessage());
        } catch (java.net.SocketTimeoutException e) {
            System.out.println("Socket timeout for " + connectionId + ": " + e.getMessage());
        } catch (java.io.EOFException e) {
            System.out.println("Client " + connectionId + " closed connection (EOF)");
        } catch (IOException e) {
            System.out.println("I/O error for " + connectionId + ": " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Unexpected error for " + connectionId + ": " + e.getMessage());
            e.printStackTrace();
        } finally {
            cleanup();
        }
    }

    private void handleHeartbeat() {
        // Rispondi al heartbeat del client
        try {
            output.println("heartbeat_ack");
            output.flush();
        } catch (Exception e) {
            System.err.println("Error sending heartbeat ack to " + connectionId + ": " + e.getMessage());
        }
    }

    private void handleLobbyMessage(GameMessage message) {
        switch (message.getAction()) {
            case "listGames":
            case "createGame":
                gameManager.routeLobbyMessage(connectionId, message);
                break;
            case "joinGame":
                String gameId = message.getGameId();
                if (gameId != null && !gameId.isEmpty()) {
                    this.currentGameId = gameId;
                    this.pendingGameJoin = true;
                    System.out.println("SocketClientHandler " + connectionId + " joined game: " + gameId);
                }
                gameManager.routeLobbyMessage(connectionId, message);
                break;
            case "addPlayer":
                if (currentGameId != null) {
                    joinSpecificGame(message);
                } else {
                    reportError("No game selected. Use joinGame first.");
                }
                break;
            default:
                reportError("Invalid lobby command: " + message.getAction());
        }
    }

    private void handleGameMessage(GameMessage message) {
        if (currentGameId == null) {
            reportError("Not in a game");
            return;
        }

        GameController gameController = gameManager.getGame(currentGameId);
        if (gameController == null) {
            reportError("Game no longer exists: " + currentGameId);
            return;
        }

        if ("addPlayer".equals(message.getAction())) {
            this.playerName = message.getPlayerName();
            gameController.addPendingConnection(this.playerName, this);
        }

        gameController.createAndAddToPileCommand(message);
    }

    private void joinSpecificGame(GameMessage message) {
        if (currentGameId == null) {
            reportError("No game selected");
            return;
        }

        GameController gameController = gameManager.getGame(currentGameId);
        if (gameController == null) {
            reportError("Game does not exist: " + currentGameId);
            return;
        }

        this.playerName = message.getPlayerName();
        gameManager.removeFromLobby(connectionId);
        gameController.addPendingConnection(this.playerName, this);
        gameController.createAndAddToPileCommand(message);

        inLobby = false;
        pendingGameJoin = false;

        System.out.println("SocketClientHandler " + connectionId + " requested to join game " + currentGameId + " as " + playerName + " (pending verification)");
    }

    /**
     * Sets current game.
     *
     * @param gameId the game id
     */
    public void setCurrentGame(String gameId) {
        this.currentGameId = gameId;
        this.inLobby = false;
    }

    private void cleanup() {
        System.out.println("Cleaning up connection for: " + connectionId + " (player: " + playerName + ")");

        // Ferma il monitor del heartbeat
        isRunning.set(false);
        if (heartbeatExecutor != null && !heartbeatExecutor.isShutdown()) {
            heartbeatExecutor.shutdown();
            try {
                if (!heartbeatExecutor.awaitTermination(1, TimeUnit.SECONDS)) {
                    heartbeatExecutor.shutdownNow();
                }
            } catch (InterruptedException e) {
                heartbeatExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }

        if (inLobby) {
            gameManager.removeFromLobby(connectionId);
            System.out.println("Removed " + connectionId + " from lobby");
        } else if (currentGameId != null && playerName != null) {
            GameController game = gameManager.getGame(currentGameId);
            if (game != null) {
                try {
                    // ✅ VERIFICA: la MIA connessione è attiva nell'ObserverManager?
                    List<VirtualView> activeConnections = game.getGame().getObserverManager().getConnections();
                    boolean myConnectionIsActive = activeConnections.contains(this);

                    if (myConnectionIsActive) {
                        // ✅ La mia connessione è attiva = sono davvero nel gioco
                        Player disconnectedPlayer = game.getGame().getPlayerByName(playerName);
                        if (disconnectedPlayer != null) {
                            game.getGame().gameQuitGame(disconnectedPlayer);
                            System.out.println("Player " + playerName + " disconnected from game " + currentGameId);
                        } else {
                            game.getGame().getObserverManager().removePlayerConnection(playerName);
                            System.out.println("Player " + playerName + " connection removed (player not found in active list)");
                        }
                    } else {
                        // ✅ La mia connessione NON è attiva = ero solo in pending
                        System.out.println("Connection " + connectionId + " was not active, ignoring cleanup for " + playerName);
                    }

                } catch (Exception e) {
                    System.err.println("Error handling disconnection for player " + playerName + ": " + e.getMessage());
                    e.printStackTrace();
                }
            } else {
                System.err.println("Game " + currentGameId + " not found during cleanup for " + connectionId);
            }
        }
    }

    @Override
    public void showGameUpdate(GameUpdateMessage state) {
        if (!isRunning.get()) {
            return;
        }

        String jsonMessage = null;
        try {
            jsonMessage = serializer.serializeGameUpdateMessage(state);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        jsonMessage = jsonMessage.replaceAll("\\n\\r|\\n|\\r|\\r\\n", "");
        this.output.println("update");
        this.output.println(jsonMessage);
        this.output.flush();
    }

    @Override
    public void showStateUpdate(StateUpdateMessage state) {
        if (!isRunning.get()) {
            return;
        }

        String jsonMessage = null;
        try {
            jsonMessage = serializer.serializeStateUpdateMessage(state);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        jsonMessage = jsonMessage.replaceAll("\\n\\r|\\n|\\r|\\r\\n", "");
        this.output.println("update");
        this.output.println(jsonMessage);
        this.output.flush();
    }

    @Override
    public void reportError(String details) {
        if (!isRunning.get()) {
            return;
        }

        details = details.replaceAll("\\n\\r|\\n|\\r|\\r\\n", "");
        this.output.println("error");
        this.output.println(details);
        this.output.flush();
    }
}