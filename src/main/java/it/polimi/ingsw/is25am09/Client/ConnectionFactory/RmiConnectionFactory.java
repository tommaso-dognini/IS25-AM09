package it.polimi.ingsw.is25am09.Client.ConnectionFactory;

import it.polimi.ingsw.is25am09.Client.GameCLI;
import it.polimi.ingsw.is25am09.Client.GameGUI;
import it.polimi.ingsw.is25am09.Client.ServerUpdateQueue;
import it.polimi.ingsw.is25am09.Client.UI;
import it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Client.VirtualServerRmi;
import it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Server.VirtualViewRmi;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.Serializer;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;
import javafx.application.Platform;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

/**
 * RMI implementation of ConnectionFactory.
 * Handles both GUI and CLI connections using RMI callbacks.
 */
public class RmiConnectionFactory implements ConnectionFactory {
    private static final int RMI_PORT = 1099;
    private static final String SERVER_NAME = "GalaxyTruckerRMI";

    private final String host;
    private final int port;
    private final Serializer serializer;

    // Connection components
    private VirtualServerRmi rmiServer;
    private ServerUpdateQueue updateQueue; // Only for GUI
    private VirtualViewRmi clientCallback;

    private boolean lobbyMode = true;
    private String gameId;

    public RmiConnectionFactory(String host, int port) {
        this.host = host;
        this.port = port;
        this.serializer = new Serializer();
    }

    @Override
    public void createConnection(UI ui) {
        if (ui instanceof GameGUI) {
            createGUIConnection((GameGUI) ui);
        } else if (ui instanceof GameCLI) {
            createCLIConnection((GameCLI) ui);
        }
    }

    /**
     * Creates RMI connection for GUI using ServerUpdateQueue
     */
    private void createGUIConnection(GameGUI gameGUI) {
        updateQueue = new ServerUpdateQueue(gameGUI);

        new Thread(() -> {
            try {
                // Connect to RMI server
                Registry registry = LocateRegistry.getRegistry(host, RMI_PORT);
                rmiServer = (VirtualServerRmi) registry.lookup(SERVER_NAME);

                // Create callback for GUI
                clientCallback = new GuiCallback(updateQueue);

                // ✅ IMPORTANTE: Registra IMMEDIATAMENTE il client in lobby
                String tempClientId = "lobby_client_" + System.currentTimeMillis();
                rmiServer.registerClient(tempClientId, clientCallback);

                System.out.println("RMI GUI connection established to " + host);
                System.out.println("Client registered in lobby with ID: " + tempClientId);

                // Initialize GUI
                Platform.runLater(() -> gameGUI.initialize(this));

            } catch (Exception e) {
                e.printStackTrace(); // ✅ Debug per vedere eventuali errori
                Platform.runLater(() ->
                        gameGUI.reportError("RMI connection failed: " + e.getMessage()));
            }
        }).start();
    }

    /**
     * Creates RMI connection for CLI with direct forwarding
     */
    private void createCLIConnection(GameCLI gameCLI) {
        new Thread(() -> {
            try {
                // Connect to RMI server
                Registry registry = LocateRegistry.getRegistry(host, RMI_PORT);
                rmiServer = (VirtualServerRmi) registry.lookup(SERVER_NAME);

                // Create callback for CLI
                clientCallback = new CliCallback(gameCLI);

                // ✅ IMPORTANTE: Registra IMMEDIATAMENTE il client in lobby per CLI
                String tempClientId = "lobby_cli_" + System.currentTimeMillis();
                rmiServer.registerClient(tempClientId, clientCallback);

                System.out.println("RMI CLI connection established to " + host);
                System.out.println("CLI client registered in lobby with ID: " + tempClientId);

                // Set server and initialize CLI (similar to GUI flow)
                gameCLI.setServer(new ServerWrapper());

                // ✅ FIX: Call initialize() instead of run() to match GUI flow
                gameCLI.initialize(this);

            } catch (Exception e) {
                e.printStackTrace(); // ✅ Debug
                gameCLI.reportError("RMI connection failed: " + e.getMessage());
            }
        }).start();
    }

    @Override
    public ServerUpdateQueue getUpdateQueue() {
        return updateQueue; // null for CLI
    }

    @Override
    public void closeConnection() {
        if (updateQueue != null) {
            updateQueue.shutdown();
        }

        if (clientCallback != null) {
            try {
                UnicastRemoteObject.unexportObject(clientCallback, true);
            } catch (Exception e) {
                System.err.println("Error closing RMI callback: " + e.getMessage());
            }
        }
    }

    @Override
    public VirtualServer createMessageSender() {
        return new ServerWrapper();
    }

    public void setLobbyMode(boolean lobbyMode) {
        this.lobbyMode = lobbyMode;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
        this.lobbyMode = false;
    }

    /**
     * RMI callback for GUI - converts RMI objects to JSON for ServerUpdateQueue
     */
    private class GuiCallback extends UnicastRemoteObject implements VirtualViewRmi {
        private static final long serialVersionUID = 1L;
        private final ServerUpdateQueue queue;

        public GuiCallback(ServerUpdateQueue queue) throws RemoteException {
            super();
            this.queue = queue;
        }

        @Override
        public void showStateUpdate(StateUpdateMessage stateUpdate) throws RemoteException {
            try {
                String json = serializer.serializeStateUpdateMessage(stateUpdate);
                queue.enqueueGameUpdate(json);
            } catch (Exception e) {
                System.err.println("Error processing state update: " + e.getMessage());
            }
        }

        @Override
        public void showGameUpdate(GameUpdateMessage update) throws RemoteException {
            try {
                String json = serializer.serializeGameUpdateMessage(update);
                queue.enqueueGameUpdate(json);
            } catch (Exception e) {
                System.err.println("Error processing game update: " + e.getMessage());
            }
        }

        @Override
        public void reportError(String details) throws RemoteException {
            queue.enqueueError(details);
        }
    }

    /**
     * RMI callback for CLI - forwards RMI objects directly to GameCLI
     */
    private class CliCallback extends UnicastRemoteObject implements VirtualViewRmi {
        private static final long serialVersionUID = 1L;
        private final GameCLI cli;

        public CliCallback(GameCLI cli) throws RemoteException {
            super();
            this.cli = cli;
        }

        @Override
        public void showStateUpdate(StateUpdateMessage stateUpdate) throws RemoteException {
            cli.handleStateUpdate(stateUpdate);
        }

        @Override
        public void showGameUpdate(GameUpdateMessage update) throws RemoteException {
            cli.handleGameUpdate(update);
        }

        @Override
        public void reportError(String details) throws RemoteException {
            cli.reportError(details);
        }
    }

    /**
     * Wrapper that implements VirtualServer and handles RMI registration
     */
    private class ServerWrapper implements VirtualServer {
        @Override
        public void send(GameMessage message) throws RemoteException {
            // ✅ Debug per vedere i messaggi inviati
            System.out.println("RMI ServerWrapper.send(): " + message.getAction() +
                    " (playerName: " + message.getPlayerName() +
                    ", gameId: " + message.getGameId() + ")");

            // ✅ Per addPlayer, registra nuovamente con il nome del giocatore
            if ("addPlayer".equals(message.getAction()) && clientCallback != null) {
                String playerName = message.getPlayerName();
                rmiServer.registerClient(playerName, clientCallback);
                System.out.println("Re-registered RMI client with player name: " + playerName);
            }

            // Send message to server
            rmiServer.send(message);
        }
    }
}