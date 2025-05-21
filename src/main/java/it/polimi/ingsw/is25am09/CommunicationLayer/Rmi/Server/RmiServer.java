package it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Server;

import it.polimi.ingsw.is25am09.Controller.Commands.GameController;
import it.polimi.ingsw.is25am09.Server.GameManager;
import it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Client.VirtualServerRmi;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

public class RmiServer extends UnicastRemoteObject implements VirtualServerRmi {
    private static final long serialVersionUID = 1L;
    private static final int RMI_PORT = 1099;
    private static final String SERVER_NAME = "GalaxyTruckerRMI";

    private final GameManager gameManager;
    private final Map<String, VirtualViewRmi> lobbyClients;
    private final Map<VirtualViewRmi, String> callbackToGameId;
    private final Map<String, String> clientToGame;
    private final AtomicLong connectionCounter = new AtomicLong(0);

    public RmiServer(GameManager gameManager) throws RemoteException {
        super();
        this.gameManager = gameManager;
        this.lobbyClients = new HashMap<>();
        this.callbackToGameId = new HashMap<>();
        this.clientToGame = new HashMap<>();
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

    @Override
    public void registerClient(String clientId, VirtualViewRmi clientCallback) {
        System.out.println("Registering client: " + clientId);

        lobbyClients.put(clientId, clientCallback);

        LobbyRmiConnection lobbyConnection = new LobbyRmiConnection(clientCallback, clientId);
        gameManager.addToLobby(clientId, lobbyConnection);

        System.out.println("Client registered in lobby: " + clientId);
    }


    @Override
    public void unregisterClient(String playerName) {
        lobbyClients.remove(playerName);

        String gameId = clientToGame.remove(playerName);
        if (gameId != null) {
            GameController game = gameManager.getGame(gameId);
            if (game != null) {
                try {
                    game.getGame().getObserverManager().removePlayerConnection(playerName);
                } catch (Exception e) {
                    System.err.println("Error removing player from game: " + e.getMessage());
                }
            }
        }

        System.out.println("Client unregistered: " + playerName);
    }

    @Override
    public void send(GameMessage message) {
        String playerName = message.getPlayerName();

        if (isLobbyMessage(message)) {
            handleLobbyMessage(message);
        } else {
            handleGameMessage(playerName, message);
        }
    }

    private boolean isLobbyMessage(GameMessage message) {
        return "listGames".equals(message.getAction()) ||
                "createGame".equals(message.getAction()) ||
                "joinGame".equals(message.getAction());
    }

    private void handleLobbyMessage(GameMessage message) {
        if (lobbyClients.isEmpty()) {
            System.err.println("No clients in lobby to handle message: " + message.getAction());
            return;
        }

        // ✅ Usa il primo client disponibile e il suo ID corretto
        Map.Entry<String, VirtualViewRmi> firstClient = lobbyClients.entrySet().iterator().next();
        String clientId = firstClient.getKey();

        System.out.println("Routing lobby message " + message.getAction() + " to client: " + clientId);
        gameManager.routeLobbyMessage(clientId, message);
    }

    private void handleGameMessage(String playerName, GameMessage message) {
        // ✅ Per addPlayer senza gameId, cerca tra i callback attivi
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

    private void handleAddPlayerMessage(String playerName, GameMessage message) {
        // ✅ Trova il callback del client che deve fare addPlayer
        VirtualViewRmi clientCallback = null;
        String clientId = null;

        // Cerca tra i client in lobby
        for (Map.Entry<String, VirtualViewRmi> entry : lobbyClients.entrySet()) {
            clientCallback = entry.getValue();
            clientId = entry.getKey();
            break; // Prendi il primo (dovrebbe essere uno solo)
        }

        if (clientCallback == null) {
            System.err.println("No callback found for addPlayer: " + playerName);
            return;
        }

        // ✅ Cerca il gameId per questo callback
        String gameId = callbackToGameId.get(clientCallback);
        if (gameId == null) {
            try {
                clientCallback.reportError("Must join a game first. Use joinGame command.");
            } catch (RemoteException e) {
                System.err.println("Error sending error message: " + e.getMessage());
            }
            return;
        }

        // ✅ Ora processa normalmente
        GameController gameController = gameManager.getGame(gameId);
        if (gameController == null) {
            System.err.println("Game not found: " + gameId);
            return;
        }

        // ✅ Rimuovi dalla lobby e registra nel gioco
        lobbyClients.remove(clientId);
        gameManager.removeFromLobby(clientId);

        clientToGame.put(playerName, gameId);
        gameController.associateConnectionWithPlayer(playerName, clientCallback);
        gameController.createAndAddToPileCommand(message);

        System.out.println("Player " + playerName + " added to game " + gameId);
    }

    private String generateConnectionId(String playerName) {
        return "rmi_" + playerName + "_" + connectionCounter.incrementAndGet();
    }

    private class LobbyRmiConnection implements it.polimi.ingsw.is25am09.CommunicationLayer.VirtualView {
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
                // ✅ Mappa il callback al gameId invece del nome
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
    }
}
