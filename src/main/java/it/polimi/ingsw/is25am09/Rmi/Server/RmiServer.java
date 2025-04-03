package it.polimi.ingsw.is25am09.Rmi.Server;

import it.polimi.ingsw.is25am09.Rmi.Client.VirtualServerRmi;
import it.polimi.ingsw.is25am09.Controller.ControllerInterface;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

public class RmiServer extends UnicastRemoteObject implements VirtualServerRmi {

    private static final int RMI_PORT = 1099;
    private static final String SERVER_NAME = "MyServerRMI";

    private final List<VirtualViewRmi> connectedClients;
    private final ControllerInterface controller;

    public RmiServer(ControllerInterface controller) throws RemoteException {
        super();
        this.controller = controller;
        this.connectedClients = new ArrayList<>();
    }

    /**
     * This constructor is used when the RmiServer is the controller itself
     */
    public RmiServer() throws RemoteException {
        super();
        this.controller = this;
        this.connectedClients = new ArrayList<>();
    }

    /**
     * Start the RMI server and register it in the RMI registry
     */
    public void startServer() {
        try {
            Registry registry = LocateRegistry.createRegistry(RMI_PORT);
            registry.rebind(SERVER_NAME, this);
            System.out.println("RMI Server started on port " + RMI_PORT);
        } catch (RemoteException e) {
            System.err.println("RMI Server startup failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void connect(VirtualViewRmi client) throws RemoteException {
        connectedClients.add(client);
        System.out.println("New client connected. Total clients: " + connectedClients.size());

        // You could send an initial message to the client
        try {
            client.showUpdate(connectedClients.size());
        } catch (RemoteException e) {
            System.err.println("Error communicating with newly connected client: " + e.getMessage());
            connectedClients.remove(client);
        }
    }

    /**
     * Broadcast a message to all connected clients
     *
     * @param message the message to broadcast
     */
    public void broadcastUpdate(Integer message) {
        List<VirtualViewRmi> disconnectedClients = new ArrayList<>();

        for (VirtualViewRmi client : connectedClients) {
            try {
                client.showUpdate(message);
            } catch (RemoteException e) {
                System.err.println("Error communicating with client: " + e.getMessage());
                disconnectedClients.add(client);
            }
        }

        // Remove disconnected clients
        connectedClients.removeAll(disconnectedClients);
    }

    /**
     * Send an error message to a specific client
     *
     * @param client the client to send the message to
     * @param errorMessage the error message
     */
    public void sendError(VirtualViewRmi client, String errorMessage) {
        try {
            client.reportError(errorMessage);
        } catch (RemoteException e) {
            System.err.println("Error sending error message to client: " + e.getMessage());
            connectedClients.remove(client);
        }
    }

    @Override
    public void disconnect(VirtualViewRmi client) throws RemoteException {
        connectedClients.remove(client);
        System.out.println("Client disconnected. Total clients: " + connectedClients.size());
    }

    @Override
    public void performGameAction(String clientId, String gameAction) {
        System.out.println("Client " + clientId + " performed action: " + gameAction);
        // Delegate to the actual controller
        controller.performGameAction(clientId, gameAction);

        // Example: broadcast the action to all clients
        for (VirtualViewRmi client : connectedClients) {
            client.notifyPlayerAction(clientId, gameAction);
        }
    }

    @Override
    public boolean registerPlayer(String playerId, String playerName) {
        System.out.println("Registering player: " + playerId + " with name: " + playerName);
        // Delegate to the actual controller
        return controller.registerPlayer(playerId, playerName);
    }

    @Override
    public boolean startGame() {
        System.out.println("Starting game with " + connectedClients.size() + " players");
        // Delegate to the actual controller
        boolean success = controller.startGame();

        if (success) {
            // Notify all clients that the game has started
            for (VirtualViewRmi client : connectedClients) {
                client.notifyGameStart();
            }
        }

        return success;
    }

    @Override
    public void endGame() {
        System.out.println("Ending game");
        // Delegate to the actual controller
        controller.endGame();

        // Example: notify clients that the game has ended with no winner
        for (VirtualViewRmi client : connectedClients) {
            client.notifyGameEnd(null);
        }
    }
}