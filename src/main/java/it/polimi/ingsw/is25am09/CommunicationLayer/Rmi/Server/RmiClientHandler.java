package it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Server;

import it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Client.VirtualServerRmi;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualView;
import it.polimi.ingsw.is25am09.Controller.Commands.GameController;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Server.GameManager;

import java.rmi.RemoteException;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * The type Rmi client handler.
 */
public class RmiClientHandler implements VirtualView {
    private static final long serialVersionUID = 1L;
    private final VirtualServerRmi server;
    private final VirtualViewRmi clientCallback;
    private final GameManager gameManager;
    private final String connectionId;

    // ⭐ STESSI CAMPI DI STATO DIz SOCKETCHANDLER
    private String playerName = null;
    private String currentGameId = null;
    private boolean inLobby = true;
    private boolean pendingGameJoin = false;

    // Heartbeat system (same as Socket)
    private static final long HEARTBEAT_TIMEOUT_MS = 30000; // 30 secondi
    private static final long HEARTBEAT_CHECK_INTERVAL_MS = 10000; // Controlla ogni 10 secondi

    private final AtomicLong lastMessageTime = new AtomicLong(System.currentTimeMillis());
    private final AtomicBoolean isRunning = new AtomicBoolean(true);
    private transient final ScheduledExecutorService heartbeatExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "RMI-Heartbeat");
        t.setDaemon(true);
        return t;
    });

    /**
     * Instantiates a new Rmi client handler.
     *
     * @param server         the server
     * @param clientCallback the client callback
     * @param gameManager    the game manager
     * @param connectionId   the connection id
     */
    public RmiClientHandler(VirtualServerRmi server, VirtualViewRmi clientCallback,
                            GameManager gameManager, String connectionId) {
        this.server = server;
        this.clientCallback = clientCallback;
        this.gameManager = gameManager;
        this.connectionId = connectionId;

        startHeartbeatMonitor();
    }

    private void startHeartbeatMonitor() {
        heartbeatExecutor.scheduleAtFixedRate(() -> {
            if (!isRunning.get()) {
                return;
            }

            long timeSinceLastMessage = System.currentTimeMillis() - lastMessageTime.get();

            if (timeSinceLastMessage > HEARTBEAT_TIMEOUT_MS) {
                System.out.println("RMI Heartbeat timeout for connection " + connectionId +
                        " (last message " + timeSinceLastMessage + "ms ago)");

                // Forza la chiusura della connessione
                try {
                    forceDisconnect("Heartbeat timeout");
                } catch (RemoteException e) {
                    System.err.println(e);
                }
            }
        }, HEARTBEAT_CHECK_INTERVAL_MS, HEARTBEAT_CHECK_INTERVAL_MS, TimeUnit.MILLISECONDS);
    }

    private void forceDisconnect(String reason) throws RemoteException {
        System.out.println("Forcing RMI disconnect for " + connectionId + ": " + reason);
        isRunning.set(false);

        // Rimuovi dal server RMI
        server.forceUnregisterClient(connectionId);
    }

    /**
     * Update last message time.
     */
    public void updateLastMessageTime() {
        lastMessageTime.set(System.currentTimeMillis());
    }

    /**
     * Handle message.
     *
     * @param message the message
     */
// ⭐ STESSA LOGICA DI GESTIONE MESSAGGI DI SOCKETCHANDLER
    public void handleMessage(GameMessage message) {
        // Aggiorna il timestamp dell'ultimo messaggio ricevuto
        updateLastMessageTime();

        System.out.println("Received RMI message from " + connectionId + ": " + message.getAction());

        if (inLobby) {
            handleLobbyMessage(message);
        } else {
            handleGameMessage(message);
        }
    }

    // ⭐ STESSA LOGICA LOBBY DI SOCKETCHANDLER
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
                    System.out.println("RmiClientHandler " + connectionId + " joined game: " + gameId);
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

    // ⭐ STESSA LOGICA GAME DI SOCKETCHANDLER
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

    // ⭐ STESSA LOGICA JOIN SPECIFIC GAME DI SOCKETCHANDLER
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
        gameManager.removeFromLobby(connectionId);                    // ⭐ RIMOZIONE DALLA LOBBY
        gameController.addPendingConnection(this.playerName, this);   // ⭐ AGGIUNGE PENDING CONNECTION
        gameController.createAndAddToPileCommand(message);

        inLobby = false;                                              // ⭐ NON PIÙ IN LOBBY
        pendingGameJoin = false;                                      // ⭐ JOIN COMPLETATO

        System.out.println("RmiClientHandler " + connectionId + " requested to join game " +
                currentGameId + " as " + playerName + " (pending verification)");
    }

    /**
     * Sets current game.
     *
     * @param gameId the game id
     */
    public void setCurrentGame(String gameId) {
        this.currentGameId = gameId;
//        this.inLobby = false;
    }

    /**
     * Cleanup.
     */
// ⭐ STESSA LOGICA CLEANUP DI SOCKETCHANDLER
    public void cleanup() {
        System.out.println("Cleaning up RMI connection for: " + connectionId + " (player: " + playerName + ")");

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
            System.out.println("Removed RMI " + connectionId + " from lobby");
        } else if (currentGameId != null && playerName != null) {
            GameController game = gameManager.getGame(currentGameId);
            if (game != null) {
                try {
                    // ⭐ STESSA VERIFICA DI SOCKETCHANDLER: la connessione è attiva?
                    List<VirtualView> activeConnections = game.getGame().getObserverManager().getConnections();
                    boolean myConnectionIsActive = activeConnections.contains(this);

                    if (myConnectionIsActive) {
                        // ⭐ La mia connessione è attiva = sono davvero nel gioco
                        Player disconnectedPlayer = game.getGame().getPlayerByName(playerName);
                        if (disconnectedPlayer != null) {
                            game.getGame().gameQuitGame(disconnectedPlayer);
                            System.out.println("RMI Player " + playerName + " disconnected from game " + currentGameId);
                        } else {
                            game.getGame().getObserverManager().removePlayerConnection(playerName);
                            System.out.println("RMI Player " + playerName + " connection removed (player not found in active list)");
                        }
                    } else {
                        // ⭐ La mia connessione NON è attiva = ero solo in pending
                        System.out.println("RMI Connection " + connectionId + " was not active, ignoring cleanup for " + playerName);
                    }

                } catch (Exception e) {
                    System.err.println("Error handling RMI disconnection for player " + playerName + ": " + e.getMessage());
                    e.printStackTrace();
                }
            } else {
                System.err.println("Game " + currentGameId + " not found during cleanup for RMI " + connectionId);
            }
        }
    }

    // ⭐ IMPLEMENTAZIONE VIRTUALVIEW - DELEGAZIONE AL CALLBACK RMI
    @Override
    public void showGameUpdate(GameUpdateMessage state) {
        if (!isRunning.get()) {
            return;
        }

        try {
            clientCallback.showGameUpdate(state);
        } catch (RemoteException e) {
            System.err.println("RMI Error sending game update to " + connectionId + ": " + e.getMessage());
            try {
                forceDisconnect("Heartbeat timeout");
            } catch (RemoteException ex) {
                System.err.println(ex);
            }
        }
    }

    @Override
    public void showStateUpdate(StateUpdateMessage state) {
        if (!isRunning.get()) {
            return;
        }

        try {
            clientCallback.showStateUpdate(state);
        } catch (RemoteException e) {
            System.err.println("RMI Error sending state update to " + connectionId + ": " + e.getMessage());
            try {
                forceDisconnect("Failed to send state update");
            } catch (RemoteException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    @Override
    public void reportError(String details) {
        if (!isRunning.get()) {
            return;
        }

        try {
            clientCallback.reportError(details);
        } catch (RemoteException e) {
            System.err.println("RMI Error sending error to " + connectionId + ": " + e.getMessage());
            try {
                forceDisconnect("Failed to send error");
            } catch (RemoteException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    @Override
    public void ping() throws RemoteException {
        updateLastMessageTime();
        // Delega al client callback
        clientCallback.ping();
    }

    /**
     * Gets connection id.
     *
     * @return the connection id
     */
// ⭐ GETTERS PER DEBUG (stessi di SocketClientHandler)
    public String getConnectionId() { return connectionId; }

    /**
     * Gets player name.
     *
     * @return the player name
     */
    public String getPlayerName() { return playerName; }

    /**
     * Gets current game id.
     *
     * @return the current game id
     */
    public String getCurrentGameId() { return currentGameId; }

    /**
     * Is in lobby boolean.
     *
     * @return the boolean
     */
    public boolean isInLobby() { return inLobby; }

    /**
     * Is pending game join boolean.
     *
     * @return the boolean
     */
    public boolean isPendingGameJoin() { return pendingGameJoin; }

    /**
     * Gets is running.
     *
     * @return the is running
     */
    public AtomicBoolean getIsRunning() { return isRunning; }
}