package it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Server;

import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualView;
import it.polimi.ingsw.is25am09.Controller.Commands.GameController;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Server.GameManager;
import it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Client.VirtualServerRmi;
import it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Server.VirtualViewRmi;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public class RmiServer extends UnicastRemoteObject implements VirtualServerRmi {
    private static final long serialVersionUID = 1L;
    private static final int RMI_PORT = 1099;
    private static final String SERVER_NAME = "GalaxyTruckerRMI";

    // Heartbeat configuration
    private static final long HEARTBEAT_INTERVAL_MS = 20000; // Controlla ogni 20 secondi
    private static final long CLIENT_TIMEOUT_MS = 45000;     // Timeout dopo 45 secondi di inattività

    private final GameManager gameManager;
    private final Map<String, VirtualViewRmi> lobbyClients;
    private final Map<VirtualViewRmi, String> callbackToGameId;
    private final Map<String, String> clientToGame;

    // NEW: Track pending player names for each client
    private final Map<String, String> clientToPendingPlayerName;

    private final AtomicLong connectionCounter = new AtomicLong(0);

    // Heartbeat system
    private final Map<String, Long> clientLastSeen = new ConcurrentHashMap<>();
    private final ScheduledExecutorService heartbeatExecutor;
    private volatile boolean serverRunning = true;

    public RmiServer(GameManager gameManager) throws RemoteException {
        super();
        this.gameManager = gameManager;
        this.lobbyClients = new HashMap<>();
        this.callbackToGameId = new HashMap<>();
        this.clientToGame = new HashMap<>();
        this.clientToPendingPlayerName = new HashMap<>();

        // Initialize heartbeat system
        this.heartbeatExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "RMI-HeartbeatMonitor");
            t.setDaemon(true);
            return t;
        });

        startHeartbeatMonitor();
    }

    private void startHeartbeatMonitor() {
        heartbeatExecutor.scheduleAtFixedRate(() -> {
            if (!serverRunning) {
                return;
            }

            try {
                checkAllClientConnections();
            } catch (Exception e) {
                System.err.println("Error in heartbeat monitor: " + e.getMessage());
                e.printStackTrace();
            }
        }, HEARTBEAT_INTERVAL_MS, HEARTBEAT_INTERVAL_MS, TimeUnit.MILLISECONDS);

        System.out.println("RMI Heartbeat monitor started (interval: " + HEARTBEAT_INTERVAL_MS + "ms, timeout: " + CLIENT_TIMEOUT_MS + "ms)");
    }

    private void checkAllClientConnections() {
        long currentTime = System.currentTimeMillis();
        System.out.println("🔍 RMI Heartbeat check - " + lobbyClients.size() + " lobby clients, " + clientToGame.size() + " game clients");
        List<String> deadClients = new ArrayList<>();

        // Check lobby clients
        synchronized (lobbyClients) {
            for (Map.Entry<String, VirtualViewRmi> entry : lobbyClients.entrySet()) {
                String clientId = entry.getKey();
                VirtualViewRmi client = entry.getValue();

                Long lastSeen = clientLastSeen.get(clientId);
                if (lastSeen == null) {
                    lastSeen = currentTime; // Prima volta che vediamo questo client
                    clientLastSeen.put(clientId, lastSeen);
                }

                long timeSinceLastSeen = currentTime - lastSeen;

                if (timeSinceLastSeen > CLIENT_TIMEOUT_MS) {
                    // Timeout reached, test the connection
                    if (!pingClient(client, clientId)) {
                        deadClients.add(clientId);
                        System.out.println("RMI Client " + clientId + " failed heartbeat (inactive for " + timeSinceLastSeen + "ms)");
                    } else {
                        // Client responded, update last seen time
                        clientLastSeen.put(clientId, currentTime);
                    }
                } else {
                    // Client is still fresh, do a lightweight ping
                    if (!pingClient(client, clientId)) {
                        deadClients.add(clientId);
                        System.out.println("RMI Client " + clientId + " connection lost during ping");
                    }
                }
            }
        }

        // Check game clients (clients that moved from lobby to game)
        for (Map.Entry<String, String> entry : clientToGame.entrySet()) {
            String playerName = entry.getKey();
            String gameId = entry.getValue();

            Long lastSeen = clientLastSeen.get(playerName);
            if (lastSeen != null) {
                long timeSinceLastSeen = currentTime - lastSeen;
                if (timeSinceLastSeen > CLIENT_TIMEOUT_MS) {
                    // Test if player is still in game and reachable
                    GameController game = gameManager.getGame(gameId);
                    if (game != null) {
                        // Try to find the player's connection
                        boolean isStillConnected = testGamePlayerConnection(game, playerName);
                        if (!isStillConnected) {
                            deadClients.add(playerName);
                            System.out.println("RMI Game player " + playerName + " failed heartbeat in game " + gameId);
                        } else {
                            clientLastSeen.put(playerName, currentTime);
                        }
                    }
                }
            }
        }

        // Remove dead clients
        for (String deadClient : deadClients) {
            System.out.println("Removing dead RMI client: " + deadClient);
            unregisterClient(deadClient);
        }
    }

    private boolean pingClient(VirtualViewRmi client, String clientId) {
        try {
            client.ping();
            return true;
        } catch (RemoteException e) {
            System.out.println("RMI ping failed for client " + clientId + ": " + e.getMessage());
            return false;
        }
    }

    private boolean testGamePlayerConnection(GameController game, String playerName) {
        try {
            // Find the player's VirtualView connection and test it
            List<VirtualView> connections =
                    game.getGame().getObserverManager().getConnections();

            for (VirtualView connection : connections) {
                if (connection instanceof VirtualViewRmi) {
                    VirtualViewRmi rmiConnection = (VirtualViewRmi) connection;
                    try {
                        rmiConnection.ping();
                        return true; // At least one connection is alive for this game
                    } catch (RemoteException e) {
                        // This connection is dead, continue checking others
                    }
                }
            }
            return false; // No alive connections found
        } catch (Exception e) {
            return false;
        }
    }

    public void startServer() throws RemoteException {
        try {
            Registry registry = LocateRegistry.createRegistry(RMI_PORT);
            registry.rebind(SERVER_NAME, this);
            System.out.println("RMI Server started on port " + RMI_PORT);
        } catch (RemoteException e) {
            System.err.println("RMI Server startup failed: " + e.getMessage());
            throw e;
        }
    }

    public void stopServer() {
        serverRunning = false;
        if (heartbeatExecutor != null && !heartbeatExecutor.isShutdown()) {
            heartbeatExecutor.shutdown();
            try {
                if (!heartbeatExecutor.awaitTermination(2, TimeUnit.SECONDS)) {
                    heartbeatExecutor.shutdownNow();
                }
            } catch (InterruptedException e) {
                heartbeatExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        System.out.println("RMI Server stopped");
    }

    @Override
    public void registerClient(String clientId, VirtualViewRmi clientCallback) {
        System.out.println("Registering client: " + clientId);

        synchronized (lobbyClients) {
            lobbyClients.put(clientId, clientCallback);
        }

        // Update last seen time
        clientLastSeen.put(clientId, System.currentTimeMillis());

        LobbyRmiConnection lobbyConnection = new LobbyRmiConnection(clientCallback, clientId);
        gameManager.addToLobby(clientId, lobbyConnection);

        System.out.println("Client registered in lobby: " + clientId);
    }

    @Override
    public void execute(GameMessage message) {
        // Update last seen time for the sender
        String playerName = message.getPlayerName();
        if (playerName != null && !playerName.isEmpty()) {
            clientLastSeen.put(playerName, System.currentTimeMillis());
        }

        if (isLobbyMessage(message)) {
            handleLobbyMessage(message);
        } else {
            handleGameMessage(playerName, message);
        }
    }

    @Override
    public void heartbeat(String clientId) throws RemoteException {
        // Update last seen time when client sends explicit heartbeat
        clientLastSeen.put(clientId, System.currentTimeMillis());
        System.out.println("💓 RMI Heartbeat received from: " + clientId);
        // Return normally (implicit ACK)
    }

    private boolean isLobbyMessage(GameMessage message) {
        return "listGames".equals(message.getAction()) ||
                "createGame".equals(message.getAction()) ||
                "joinGame".equals(message.getAction());
    }

    private void handleLobbyMessage(GameMessage message) {
        synchronized (lobbyClients) {
            if (lobbyClients.isEmpty()) {
                System.err.println("No clients in lobby to handle message: " + message.getAction());
                return;
            }

            // Use the first client available and its correct ID
            Map.Entry<String, VirtualViewRmi> firstClient = lobbyClients.entrySet().iterator().next();
            String clientId = firstClient.getKey();

            System.out.println("Routing lobby message " + message.getAction() + " to client: " + clientId);
            gameManager.routeLobbyMessage(clientId, message);
        }
    }

    private void handleGameMessage(String playerName, GameMessage message) {
        // For addPlayer, handle specially - don't remove from lobby yet
        if ("addPlayer".equals(message.getAction())) {
            handleAddPlayerMessage(playerName, message);
            return;
        }

        String gameId = clientToGame.get(playerName);
        if (gameId == null) {
            System.err.println("Player not in any game: " + playerName);
            return;
        }

        GameController gameController = gameManager.getGame(gameId);
        if (gameController == null) {
            System.err.println("Game not found: " + gameId);
            return;
        }

        gameController.createAndAddToPileCommand(message);
    }

    // MODIFIED: Don't remove from lobby immediately
    private void handleAddPlayerMessage(String playerName, GameMessage message) {
        // Find the callback of the client that needs to do addPlayer
        VirtualViewRmi clientCallback = null;
        String clientId = null;

        // Search among lobby clients
        synchronized (lobbyClients) {
            for (Map.Entry<String, VirtualViewRmi> entry : lobbyClients.entrySet()) {
                clientCallback = entry.getValue();
                clientId = entry.getKey();
                break; // Take the first (should be only one)
            }
        }

        if (clientCallback == null) {
            System.err.println("No callback found for addPlayer: " + playerName);
            return;
        }

        // Find the gameId for this callback
        String gameId = callbackToGameId.get(clientCallback);
        if (gameId == null) {
            try {
                clientCallback.reportError("Must join a game first. Use joinGame command.");
            } catch (RemoteException e) {
                System.err.println("Error sending error message: " + e.getMessage());
            }
            return;
        }

        GameController gameController = gameManager.getGame(gameId);
        if (gameController == null) {
            System.err.println("Game not found: " + gameId);
            return;
        }

        // NEW: Store the pending player name but DON'T remove from lobby yet
        clientToPendingPlayerName.put(clientId, playerName);

        // Add pending connection and process the command
        gameController.addPendingConnection(playerName, clientCallback);
        gameController.createAndAddToPileCommand(message);

        System.out.println("Player " + playerName + " requested to join game " + gameId + " (pending verification - staying in lobby)");
    }

    // NEW: Method called when player name is accepted
    public void confirmPlayerName(String clientId, String playerName) {
        System.out.println("Confirming player name: " + playerName + " for client: " + clientId);

        // Find the gameId
        VirtualViewRmi clientCallback;
        synchronized (lobbyClients) {
            clientCallback = lobbyClients.get(clientId);
        }

        if (clientCallback == null) {
            System.err.println("Client not found in lobby for confirmation: " + clientId);
            return;
        }

        String gameId = callbackToGameId.get(clientCallback);
        if (gameId == null) {
            System.err.println("No game found for client during confirmation: " + clientId);
            return;
        }

        // NOW remove from lobby and add to game
        synchronized (lobbyClients) {
            lobbyClients.remove(clientId);
        }
        gameManager.removeFromLobby(clientId);

        clientToGame.put(playerName, gameId);
        clientToPendingPlayerName.remove(clientId);

        System.out.println("Player " + playerName + " confirmed and moved to game " + gameId);
    }

    // NEW: Method called when player name is rejected
    public void rejectPlayerName(String clientId, String playerName, String reason) {
        System.out.println("Rejecting player name: " + playerName + " for client: " + clientId + " - Reason: " + reason);

        // Remove from pending but keep in lobby so they can try again
        clientToPendingPlayerName.remove(clientId);

        System.out.println("Player " + playerName + " rejected, client " + clientId + " remains in lobby");
    }

    @Override
    public void unregisterClient(String clientId) {
        System.out.println("Unregistering client: " + clientId);

        // Remove from heartbeat tracking
        clientLastSeen.remove(clientId);

        // Remove from lobby
        VirtualViewRmi removedCallback;
        synchronized (lobbyClients) {
            removedCallback = lobbyClients.remove(clientId);
        }

        // Clean up pending player name
        String pendingPlayerName = clientToPendingPlayerName.remove(clientId);
        if (pendingPlayerName != null) {
            System.out.println("Removed pending player name: " + pendingPlayerName + " for client: " + clientId);
        }

        // Find if this client was in a game
        String gameId = clientToGame.remove(clientId);
        if (gameId != null) {
            // Client was in a game
            GameController game = gameManager.getGame(gameId);
            if (game != null) {
                try {
                    // Find the player in the game that corresponds to this clientId
                    Player disconnectedPlayer = null;
                    for (Player player : game.getGame().getPlayers()) {
                        if (player.getName().equals(clientId)) {
                            disconnectedPlayer = player;
                            break;
                        }
                    }

                    if (disconnectedPlayer != null) {
                        // Player was confirmed - involuntary disconnection
                        game.getGame().gameQuitGame(disconnectedPlayer);
                        System.out.println("RMI Client " + clientId + " disconnected from game " + gameId);
                    } else {
                        // Player might have been pending verification
                        game.getGame().getObserverManager().removePendingConnection(removedCallback);
                        game.getGame().getObserverManager().removePlayerConnection(clientId);
                        System.out.println("RMI Client " + clientId + " removed (pending or not found)");
                    }

                } catch (Exception e) {
                    System.err.println("Error handling RMI disconnection for client " + clientId + ": " + e.getMessage());
                    e.printStackTrace();
                }
            }
        } else {
            // Was only in lobby
            gameManager.removeFromLobby(clientId);
        }

        // Cleanup maps
        callbackToGameId.entrySet().removeIf(entry -> gameId != null && gameId.equals(entry.getValue()));

        System.out.println("Client unregistered: " + clientId);
    }

    private String generateConnectionId(String playerName) {
        return "rmi_" + playerName + "_" + connectionCounter.incrementAndGet();
    }

    private class LobbyRmiConnection implements VirtualView {
        private final VirtualViewRmi callback;
        private final String clientId;

        public LobbyRmiConnection(VirtualViewRmi callback, String clientId) {
            this.callback = callback;
            this.clientId = clientId;
        }

        @Override
        public void reportError(String errorDetails) throws RemoteException {
            if (errorDetails.startsWith("JOINED_GAME:")) {
                String gameId = errorDetails.substring("JOINED_GAME:".length());
                // Map the callback to gameId instead of name
                callbackToGameId.put(callback, gameId);
                System.out.println("Client " + clientId + " mapped to game: " + gameId);
            }
            callback.reportError(errorDetails);
        }

        @Override
        public void showStateUpdate(StateUpdateMessage message) throws RemoteException {
            callback.showStateUpdate(message);
        }

        @Override
        public void showGameUpdate(GameUpdateMessage message) throws RemoteException {
            callback.showGameUpdate(message);
        }

        @Override
        public void ping() throws RemoteException {
        }
    }

    // Inner classes for GUI and CLI callbacks with new methods
    public class GuiCallback extends UnicastRemoteObject implements VirtualViewRmi {
        private static final long serialVersionUID = 1L;
        private final VirtualViewRmi originalCallback;
        private final String clientId;

        public GuiCallback(VirtualViewRmi originalCallback, String clientId) throws RemoteException {
            super();
            this.originalCallback = originalCallback;
            this.clientId = clientId;
        }

        @Override
        public void showStateUpdate(StateUpdateMessage stateUpdate) throws RemoteException {
            originalCallback.showStateUpdate(stateUpdate);
        }

        @Override
        public void showGameUpdate(GameUpdateMessage update) throws RemoteException {
            originalCallback.showGameUpdate(update);
        }

        @Override
        public void reportError(String details) throws RemoteException {
            originalCallback.reportError(details);
        }

        @Override
        public void ping() throws RemoteException {
            originalCallback.ping();
        }

        @Override
        public void onPlayerNameAccepted(String playerName) throws RemoteException {
            confirmPlayerName(clientId, playerName);
        }

        @Override
        public void onPlayerNameRejected(String playerName, String reason) throws RemoteException {
            rejectPlayerName(clientId, playerName, reason);
        }
    }

    public class CliCallback extends UnicastRemoteObject implements VirtualViewRmi {
        private static final long serialVersionUID = 1L;
        private final VirtualViewRmi originalCallback;
        private final String clientId;

        public CliCallback(VirtualViewRmi originalCallback, String clientId) throws RemoteException {
            super();
            this.originalCallback = originalCallback;
            this.clientId = clientId;
        }

        @Override
        public void showStateUpdate(StateUpdateMessage stateUpdate) throws RemoteException {
            originalCallback.showStateUpdate(stateUpdate);
        }

        @Override
        public void showGameUpdate(GameUpdateMessage update) throws RemoteException {
            originalCallback.showGameUpdate(update);
        }

        @Override
        public void reportError(String details) throws RemoteException {
            originalCallback.reportError(details);
        }

        @Override
        public void ping() throws RemoteException {
            originalCallback.ping();
        }

        @Override
        public void onPlayerNameAccepted(String playerName) throws RemoteException {
            confirmPlayerName(clientId, playerName);
        }

        @Override
        public void onPlayerNameRejected(String playerName, String reason) throws RemoteException {
            rejectPlayerName(clientId, playerName, reason);
        }
    }
}