package it.polimi.ingsw.is25am09.Client.ConnectionFactory;

import it.polimi.ingsw.is25am09.Client.ClientConnection;
import it.polimi.ingsw.is25am09.Client.GameGUI;
import it.polimi.ingsw.is25am09.Client.ServerUpdateQueue;
import javafx.application.Platform;

import java.rmi.server.UnicastRemoteObject;

/**
 * RMI implementation of ConnectionFactory.
 * This is a skeleton that will need to be implemented when RMI support is added.
 */
public class RmiConnectionFactory implements ConnectionFactory {
    private final String host;
    private final int port;
    private ServerUpdateQueue updateQueue;
    private Object rmiServerStub; // Will be the actual RMI stub
    private ClientConnection clientStub; // Will be the exported client stub

    public RmiConnectionFactory(String host, int port) {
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
                // This section is a placeholder for the actual RMI connection
                // Implementation will depend on your RMI setup

                // TODO: Replace with actual RMI lookup code
                /*
                Registry registry = LocateRegistry.getRegistry(host, port);
                rmiServerStub = registry.lookup("ServerRMI");

                // Create a client callback object to receive updates from the server
                RmiClientCallback clientCallback = new RmiClientCallback(updateQueue);
                clientStub = (ClientConnection) UnicastRemoteObject.exportObject(clientCallback, 0);

                // Register the client with the server for callbacks
                serverStub.registerClient(clientStub);
                */

                // For now, just create a dummy stub
                rmiServerStub = new Object();

                // Initialize the game GUI with the server handler
                Platform.runLater(() -> gameGUI.initialize(this)); // Will need to pass the correct stub

            } catch (Exception e) {
                updateQueue.enqueueError("Failed to connect to RMI server: " + e.getMessage());
            }
        }).start();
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

        // Clean up RMI resources
        try {
            // TODO: Implement actual RMI cleanup
            // if (clientStub != null) {
            //     UnicastRemoteObject.unexportObject(clientStub, true);
            // }
        } catch (Exception e) {
            System.err.println("Error closing RMI connection: " + e.getMessage());
        }
    }

    /**
     * Example RMI client callback implementation that would queue updates from the server.
     * This is a skeleton that will need to be implemented when RMI support is added.
     */
    private static class RmiClientCallback implements ClientConnection {
        private final ServerUpdateQueue updateQueue;

        public RmiClientCallback(ServerUpdateQueue updateQueue) {
            this.updateQueue = updateQueue;
        }

        @Override
        public void showUpdate(Object update) {
            if (update instanceof String) {
                updateQueue.enqueueGameUpdate((String) update);
            }
        }

        @Override
        public void reportError(String details) {
            updateQueue.enqueueError(details);
        }

        @Override
        public String getPlayerName() {
            // This would need to be implemented to return the player's name
            return "";
        }
    }
}