package it.polimi.ingsw.is25am09.Client.ConnectionFactory;

import it.polimi.ingsw.is25am09.Client.GameCLI;
import it.polimi.ingsw.is25am09.Client.GameGUI;
import it.polimi.ingsw.is25am09.Client.ServerUpdateListener;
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
    private static final long HEARTBEAT_INTERVAL_MS = 15000; // Send heartbeat every 15 seconds

    private final String host;
    private final int port;
    private final Serializer serializer;

    // Connection components
    private VirtualServerRmi rmiServer;
    private ServerUpdateQueue guiUpdateQueue; // For GUI
    private ServerUpdateListener cliUpdateListener; // For CLI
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
        ui.createConnectionWith(this);
    }

    /**
     * Create connection for GUI using ServerUpdateQueue (same pattern as Socket)
     */
    public void createGUIConnection(GameGUI gameGUI) {
        // Initialize the update queue for GUI
        guiUpdateQueue = new ServerUpdateQueue(gameGUI);

        new Thread(() -> {
            try {
                Registry registry = LocateRegistry.getRegistry(host, RMI_PORT);
                rmiServer = (VirtualServerRmi) registry.lookup(SERVER_NAME);

                // Create simple callback that uses the queue (like Socket)
                clientCallback = new GuiCallback(guiUpdateQueue);

                // Simple client ID generation
                currentClientId = "client_" + System.currentTimeMillis();
                rmiServer.registerClient(currentClientId, clientCallback);

                isConnected.set(true);
                startHeartbeatSender();

                System.out.println("RMI GUI connection established to " + host);
                System.out.println("Client registered with ID: " + currentClientId);

                // Initialize the GUI with this connection factory
                Platform.runLater(() -> gameGUI.initialize(this));

            } catch (Exception e) {
                isConnected.set(false);
                e.printStackTrace();
                Platform.runLater(() ->
                        gameGUI.reportError("RMI connection failed: " + e.getMessage()));
            }
        }).start();
    }

    /**
     * Create connection for CLI using ServerUpdateListener (same pattern as Socket)
     */
    public void createCLIConnection(GameCLI gameCLI) {
        new Thread(() -> {
            try {
                Registry registry = LocateRegistry.getRegistry(host, RMI_PORT);
                rmiServer = (VirtualServerRmi) registry.lookup(SERVER_NAME);

                // Create the CLI update listener (works like ServerUpdateQueue)
                cliUpdateListener = new ServerUpdateListener(gameCLI);

                // Create simple callback that uses the listener (like Socket)
                clientCallback = new CliCallback(cliUpdateListener);

                // Simple client ID generation
                currentClientId = "client_" + System.currentTimeMillis();
                rmiServer.registerClient(currentClientId, clientCallback);

                isConnected.set(true);
                startHeartbeatSender();

                System.out.println("RMI CLI connection established to " + host);
                System.out.println("CLI client registered with ID: " + currentClientId);

                // Set the server and initialize CLI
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
                System.err.println("Failed to execute RMI heartbeat: " + e.getMessage());
                isConnected.set(false);
                handleConnectionLoss();
            }
        }, HEARTBEAT_INTERVAL_MS, HEARTBEAT_INTERVAL_MS, TimeUnit.MILLISECONDS);

        System.out.println("RMI Heartbeat sender started for client: " + currentClientId);
    }

    private void handleConnectionLoss() {
        isConnected.set(false);
        System.out.println("RMI connection lost, attempting cleanup");

        if (guiUpdateQueue != null) {
            guiUpdateQueue.enqueueError("Lost connection to RMI server");
        }
        if (cliUpdateListener != null) {
            cliUpdateListener.enqueueError("Lost connection to RMI server");
        }
    }

    @Override
    public ServerUpdateQueue getUpdateQueue() {
        return guiUpdateQueue; // Will be null for CLI
    }

    @Override
    public void closeConnection() {
        isConnected.set(false);

        // Stop heartbeat sender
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

        // Unregister from RMI server
        if (rmiServer != null && currentClientId != null) {
            try {
                rmiServer.unregisterClient(currentClientId);
            } catch (RemoteException e) {
                System.err.println("Error unregistering RMI client: " + e.getMessage());
            }
        }

        // Shutdown queues/listeners
        if (guiUpdateQueue != null) {
            guiUpdateQueue.shutdown();
        }

        if (cliUpdateListener != null) {
            cliUpdateListener.shutdown();
        }

        // Cleanup RMI callback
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
     * Simple GUI callback that just forwards messages to the queue (like Socket)
     * Now implements the new VirtualViewRmi interface with name confirmation methods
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

        @Override
        public void onPlayerNameAccepted(String playerName) throws RemoteException {
            // Player name was accepted - just log it
            // The server handles all the lobby/game transition logic
            System.out.println("✅ Player name accepted: " + playerName);
        }

        @Override
        public void onPlayerNameRejected(String playerName, String reason) throws RemoteException {
            // Player name was rejected - show error but client stays in lobby for retry
            queue.enqueueError("❌ Name '" + playerName + "' rejected: " + reason + "\nYou can try again with a different name.");
            System.out.println("❌ Player name rejected: " + playerName + " - " + reason);
        }
    }

    /**
     * Simple CLI callback that just forwards messages to the listener (like Socket)
     * Now implements the new VirtualViewRmi interface with name confirmation methods
     */
    private class CliCallback extends UnicastRemoteObject implements VirtualViewRmi {
        private static final long serialVersionUID = 1L;
        private final ServerUpdateListener listener;

        public CliCallback(ServerUpdateListener listener) throws RemoteException {
            super();
            this.listener = listener;
        }

        @Override
        public void showStateUpdate(StateUpdateMessage stateUpdate) throws RemoteException {
            if (!isConnected.get()) return;

            try {
                String json = serializer.serializeStateUpdateMessage(stateUpdate);
                listener.enqueueGameUpdate(json);
            } catch (Exception e) {
                System.err.println("Error processing state update: " + e.getMessage());
            }
        }

        @Override
        public void showGameUpdate(GameUpdateMessage update) throws RemoteException {
            if (!isConnected.get()) return;

            try {
                String json = serializer.serializeGameUpdateMessage(update);
                listener.enqueueGameUpdate(json);
            } catch (Exception e) {
                System.err.println("Error processing game update: " + e.getMessage());
            }
        }

        @Override
        public void reportError(String details) throws RemoteException {
            if (!isConnected.get()) return;

            listener.enqueueError(details);
        }

        @Override
        public void ping() throws RemoteException {
            // Just return normally - this is the ping response
        }

        @Override
        public void onPlayerNameAccepted(String playerName) throws RemoteException {
            // Player name was accepted - just log it
            // The server handles all the lobby/game transition logic
            System.out.println("✅ Player name accepted: " + playerName);
        }

        @Override
        public void onPlayerNameRejected(String playerName, String reason) throws RemoteException {
            // Player name was rejected - show error but client stays in lobby for retry
            listener.enqueueError("❌ Name '" + playerName + "' rejected: " + reason + "\nYou can try again with a different name.");
            System.out.println("❌ Player name rejected: " + playerName + " - " + reason);
        }
    }

    /**
     * Simple server wrapper that just forwards messages (like Socket)
     */
    private class ServerWrapper implements VirtualServer {
        @Override
        public void execute(GameMessage message) throws RemoteException {
            if (!isConnected.get() || rmiServer == null) {
                throw new RemoteException("Not connected to RMI server");
            }

            System.out.println("RMI ServerWrapper.execute(): " + message.getAction() +
                    " (playerName: " + message.getPlayerName() +
                    ", gameId: " + message.getGameId() + ")");

            rmiServer.execute(message);
        }
    }
}