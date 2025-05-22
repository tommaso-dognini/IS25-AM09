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
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class RmiConnectionFactory implements ConnectionFactory {
    private static final int RMI_PORT = 1099;
    private static final String SERVER_NAME = "GalaxyTruckerRMI";

    // Heartbeat configuration
    private static final long HEARTBEAT_INTERVAL_MS = 15000; // Send heartbeat every 15 seconds

    private final String host;
    private final int port;
    private final Serializer serializer;

    // Connection components
    private VirtualServerRmi rmiServer;
    private ServerUpdateQueue updateQueue; // Only for GUI
    private VirtualViewRmi clientCallback;
    private String currentClientId;

    // Heartbeat system
    private ScheduledExecutorService heartbeatSender;
    private final AtomicBoolean isConnected = new AtomicBoolean(false);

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

    private void createGUIConnection(GameGUI gameGUI) {
        updateQueue = new ServerUpdateQueue(gameGUI);

        new Thread(() -> {
            try {
                Registry registry = LocateRegistry.getRegistry(host, RMI_PORT);
                rmiServer = (VirtualServerRmi) registry.lookup(SERVER_NAME);

                clientCallback = new GuiCallback(updateQueue);

                currentClientId = "lobby_client_" + System.currentTimeMillis();
                rmiServer.registerClient(currentClientId, clientCallback);

                isConnected.set(true);
                startHeartbeatSender();

                System.out.println("RMI GUI connection established to " + host);
                System.out.println("Client registered in lobby with ID: " + currentClientId);

                Platform.runLater(() -> gameGUI.initialize(this));

            } catch (Exception e) {
                isConnected.set(false);
                e.printStackTrace();
                Platform.runLater(() ->
                        gameGUI.reportError("RMI connection failed: " + e.getMessage()));
            }
        }).start();
    }

    private void createCLIConnection(GameCLI gameCLI) {
        new Thread(() -> {
            try {
                Registry registry = LocateRegistry.getRegistry(host, RMI_PORT);
                rmiServer = (VirtualServerRmi) registry.lookup(SERVER_NAME);

                clientCallback = new CliCallback(gameCLI);

                currentClientId = "lobby_cli_" + System.currentTimeMillis();
                rmiServer.registerClient(currentClientId, clientCallback);

                isConnected.set(true);
                startHeartbeatSender();

                System.out.println("RMI CLI connection established to " + host);
                System.out.println("CLI client registered in lobby with ID: " + currentClientId);

                gameCLI.setServer(new ServerWrapper());
                gameCLI.initialize(this);

            } catch (Exception e) {
                isConnected.set(false);
                e.printStackTrace();
                gameCLI.reportError("RMI connection failed: " + e.getMessage());
            }
        }).start();
    }

    private void startHeartbeatSender() {
        heartbeatSender = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "RMI-HeartbeatSender-" + currentClientId);
            t.setDaemon(true);
            return t;
        });

        heartbeatSender.scheduleAtFixedRate(() -> {
            if (!isConnected.get() || rmiServer == null || currentClientId == null) {
                return;
            }

            try {
                rmiServer.heartbeat(currentClientId);
            } catch (RemoteException e) {
                System.err.println("Failed to send RMI heartbeat: " + e.getMessage());
                isConnected.set(false);
                handleConnectionLoss();
            }
        }, HEARTBEAT_INTERVAL_MS, HEARTBEAT_INTERVAL_MS, TimeUnit.MILLISECONDS);

        System.out.println("RMI Heartbeat sender started for client: " + currentClientId);
    }

    private void handleConnectionLoss() {
        isConnected.set(false);
        System.out.println("RMI connection lost, attempting cleanup");

        if (updateQueue != null) {
            updateQueue.enqueueError("Lost connection to RMI server");
        }
    }

    @Override
    public ServerUpdateQueue getUpdateQueue() {
        return updateQueue; // null for CLI
    }

    @Override
    public void closeConnection() {
        isConnected.set(false);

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

        if (rmiServer != null && currentClientId != null) {
            try {
                rmiServer.unregisterClient(currentClientId);
            } catch (RemoteException e) {
                System.err.println("Error unregistering RMI client: " + e.getMessage());
            }
        }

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

    private class GuiCallback extends UnicastRemoteObject implements VirtualViewRmi {
        private static final long serialVersionUID = 1L;
        private final ServerUpdateQueue queue;

        public GuiCallback(ServerUpdateQueue queue) throws RemoteException {
            super();
            this.queue = queue;
        }

        @Override
        public void showStateUpdate(StateUpdateMessage stateUpdate) throws RemoteException {
            if (!isConnected.get()) return;

            try {
                String json = serializer.serializeStateUpdateMessage(stateUpdate);
                queue.enqueueGameUpdate(json);
            } catch (Exception e) {
                System.err.println("Error processing state update: " + e.getMessage());
            }
        }

        @Override
        public void showGameUpdate(GameUpdateMessage update) throws RemoteException {
            if (!isConnected.get()) return;

            try {
                String json = serializer.serializeGameUpdateMessage(update);
                queue.enqueueGameUpdate(json);
            } catch (Exception e) {
                System.err.println("Error processing game update: " + e.getMessage());
            }
        }

        @Override
        public void reportError(String details) throws RemoteException {
            if (!isConnected.get()) return;

            queue.enqueueError(details);
        }

        @Override
        public void ping() throws RemoteException {
            // Just return normally - this is the ping response
        }
    }

    private class CliCallback extends UnicastRemoteObject implements VirtualViewRmi {
        private static final long serialVersionUID = 1L;
        private final GameCLI cli;

        public CliCallback(GameCLI cli) throws RemoteException {
            super();
            this.cli = cli;
        }

        @Override
        public void showStateUpdate(StateUpdateMessage stateUpdate) throws RemoteException {
            if (!isConnected.get()) return;

            cli.handleStateUpdate(stateUpdate);
        }

        @Override
        public void showGameUpdate(GameUpdateMessage update) throws RemoteException {
            if (!isConnected.get()) return;

            cli.handleGameUpdate(update);
        }

        @Override
        public void reportError(String details) throws RemoteException {
            if (!isConnected.get()) return;

            cli.reportError(details);
        }

        @Override
        public void ping() throws RemoteException {
            // Just return normally - this is the ping response
        }
    }

    private class ServerWrapper implements VirtualServer {
        @Override
        public void send(GameMessage message) throws RemoteException {
            if (!isConnected.get() || rmiServer == null) {
                throw new RemoteException("Not connected to RMI server");
            }

            System.out.println("RMI ServerWrapper.send(): " + message.getAction() +
                    " (playerName: " + message.getPlayerName() +
                    ", gameId: " + message.getGameId() + ")");

            if ("addPlayer".equals(message.getAction()) && clientCallback != null) {
                String playerName = message.getPlayerName();
                // Update client ID to player name for better tracking
                String oldClientId = currentClientId;
                currentClientId = playerName;

                try {
                    rmiServer.unregisterClient(oldClientId);
                    rmiServer.registerClient(currentClientId, clientCallback);
                    System.out.println("Re-registered RMI client from " + oldClientId + " to " + currentClientId);
                } catch (RemoteException e) {
                    System.err.println("Error re-registering client: " + e.getMessage());
                    currentClientId = oldClientId; // Rollback
                }
            }

            rmiServer.send(message);
        }
    }
}