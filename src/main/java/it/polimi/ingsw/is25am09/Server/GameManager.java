package it.polimi.ingsw.is25am09.Server;

import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;
import it.polimi.ingsw.is25am09.Controller.Commands.GameController;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualView;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class GameManager {
    private static GameManager instance;
    private final Map<String, GameController> activeGames;
    private final Map<String, VirtualView> lobbyConnections;
    private volatile boolean running = true;

    private GameManager() {
        this.activeGames = new ConcurrentHashMap<>();
        this.lobbyConnections = new ConcurrentHashMap<>();
    }

    public static synchronized GameManager getInstance() {
        if (instance == null) {
            instance = new GameManager();
        }
        return instance;
    }

    // ============ LOBBY OPERATIONS ============

    public void addToLobby(String connectionId, VirtualView connection) {
        if (!running) return;
        lobbyConnections.put(connectionId, connection);
        System.out.println("Connection " + connectionId + " added to lobby");
    }

    public void removeFromLobby(String connectionId) {
        VirtualView removed = lobbyConnections.remove(connectionId);
        if (removed != null) {
            System.out.println("Connection " + connectionId + " removed from lobby");
        }
    }

    public List<GameInfo> getGamesList() {
        List<GameInfo> gamesList = new ArrayList<>();

        for (Map.Entry<String, GameController> entry : activeGames.entrySet()) {
            String gameId = entry.getKey();
            GameController controller = entry.getValue();

            try {
                int playerCount = controller.getGame().getPlayers().size();
                String state = controller.getGame().getObserverManager().stateToString(controller.getGame().getState());
                boolean joinable = "WAITING".equals(state) && playerCount < 4;

                GameInfo info = new GameInfo(gameId, playerCount, state, joinable);
                gamesList.add(info);
            } catch (Exception e) {
                System.err.println("Error getting info for game " + gameId + ": " + e.getMessage());
            }
        }

        return gamesList;
    }

    public boolean createGame(String gameId) {
        if (activeGames.containsKey(gameId)) {
            return false;
        }

        GameController newGame = new GameController(gameId, this);
        activeGames.put(gameId, newGame);
        System.out.println("Created new game: " + gameId);
        return true;
    }

    public GameController getGame(String gameId) {
        return activeGames.get(gameId);
    }

    public boolean gameExists(String gameId) {
        return activeGames.containsKey(gameId);
    }

    public void removeGame(String gameId) {
        GameController controller = activeGames.remove(gameId);
        if (controller != null) {
            controller.shutdown();
            System.out.println("Removed game: " + gameId);
        }
    }

    // ============ MESSAGE ROUTING ============

    public void routeLobbyMessage(String connectionId, GameMessage message) {
        VirtualView connection = lobbyConnections.get(connectionId);
        if (connection == null) {
            System.err.println("Connection not found in lobby: " + connectionId);
            return;
        }

        try {
            switch (message.getAction()) {
                case "listGames":
                    handleListGames(connection);
                    break;
                case "createGame":
                    handleCreateGame(connection, message.getGameId());
                    break;
                case "joinGame":
                    handleJoinGame(connectionId, connection, message.getGameId());
                    break;
                default:
                    System.err.println("Unknown lobby action: " + message.getAction());
            }
        } catch (Exception e) {
            System.err.println("Error handling lobby message: " + e.getMessage());
            try {
                connection.reportError("Lobby error: " + e.getMessage());
            } catch (Exception ex) {
                System.err.println("Failed to send error message: " + ex.getMessage());
            }
        }
    }

    private void handleListGames(VirtualView connection) throws RemoteException {
        List<GameInfo> games = getGamesList();

        StringBuilder gamesList = new StringBuilder();
        gamesList.append("Available Games:\n");

        if (games.isEmpty()) {
            gamesList.append("No active games. Create a new one!\n");
        } else {
            for (GameInfo game : games) {
                gamesList.append(String.format("- %s [Players: %d/4, Status: %s, Joinable: %s]\n",
                        game.gameId, game.currentPlayers, game.status,
                        game.joinable ? "Yes" : "No"));
            }
        }

        connection.reportError("GAMES_LIST:" + gamesList.toString());
    }

    private void handleCreateGame(VirtualView connection, String gameId) throws RemoteException {
        if (gameId == null || gameId.trim().isEmpty()) {
            connection.reportError("Game name cannot be empty");
            return;
        }

        if (createGame(gameId)) {
            connection.reportError("GAME_CREATED:" + gameId);
        } else {
            connection.reportError("Game name already exists: " + gameId);
        }
    }

    private void handleJoinGame(String connectionId, VirtualView connection, String gameId) throws RemoteException {
        if (!gameExists(gameId)) {
            connection.reportError("Game does not exist: " + gameId);
            return;
        }

        GameController game = getGame(gameId);
        String gameState = game.getGame().getObserverManager().stateToString(game.getGame().getState());

        // NEW: Allow reconnection even if game started
        if ("WAITING".equals(gameState)) {
            if (game.getGame().getPlayers().size() >= 4) {
                connection.reportError("Game is full: " + gameId);
                return;
            }
        } else {
            // Game already started - only allow if there are disconnected players
            if (game.getGame().getDisconnectedPlayers().isEmpty()) {
                connection.reportError("Game already started and no disconnected players: " + gameId);
                return;
            }
        }

        removeFromLobby(connectionId);
        connection.reportError("JOINED_GAME:" + gameId);
    }

    // ============ SHUTDOWN ============

    public void shutdown() {
        System.out.println("Shutting down GameManager...");
        running = false;

        // Shutdown all active games
        for (Map.Entry<String, GameController> entry : activeGames.entrySet()) {
            System.out.println("Shutting down game: " + entry.getKey());
            try {
                for (GameController game: activeGames.values()) {
                    List<VirtualView> connections = game.getGame().getObserverManager().getConnections();
                    for (VirtualView connection : connections) {
                        connection.reportError("Server shutting down");
                    }
                }
                entry.getValue().shutdown();
            } catch (Exception e) {
                System.err.println("Error shutting down game " + entry.getKey() + ": " + e.getMessage());
            }
        }
        activeGames.clear();

        // Clear lobby connections
        for (Map.Entry<String, VirtualView> entry : lobbyConnections.entrySet()) {
            try {
                entry.getValue().reportError("Server shutting down");
            } catch (Exception e) {
                System.err.println("Error notifying lobby connection " + entry.getKey() + ": " + e.getMessage());
            }
        }
        lobbyConnections.clear();

        System.out.println("GameManager shutdown complete");
    }
}