package it.polimi.ingsw.is25am09.Rmi.Server;

import it.polimi.ingsw.is25am09.Controller.Commands.GameController;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Game.ObserverManager;
import it.polimi.ingsw.is25am09.Rmi.Client.RmiClientCallback;
import it.polimi.ingsw.is25am09.Rmi.Common.RmiServerInterface;
import it.polimi.ingsw.is25am09.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.Socket.JsonLayer.Serializer;
import it.polimi.ingsw.is25am09.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.Socket.Server.VirtualViewSocket;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;

public class RmiServer extends UnicastRemoteObject implements RmiServerInterface {
    private static final int RMI_PORT = 1099;
    private static final String SERVER_NAME = "GalaxyTruckerRMI";

    private final GameController controller;
    private final Map<String, RmiClientCallback> clients;
    private final Serializer serializer;

    public RmiServer() throws RemoteException {
        super();
        this.controller = new GameController();
        this.clients = new HashMap<>();
        this.serializer = new Serializer();
    }

    public void startServer() {
        try {
            Registry registry = LocateRegistry.createRegistry(RMI_PORT);
            registry.rebind(SERVER_NAME, this);
            System.out.println("RMI Server started on port " + RMI_PORT);
        } catch (RemoteException e) {
            System.err.println("RMI Server startup failed: " + e.getMessage());
        }
    }

    @Override
    public void registerClient(String playerName, RmiClientCallback clientCallback) throws RemoteException {
        clients.put(playerName, clientCallback);
        System.out.println("Client registered: " + playerName);

        // Register with ObserverManager
        RmiClientAdapter adapter = new RmiClientAdapter(clientCallback);
        ObserverManager.getInstance(null).addConnection(adapter, playerName);
    }

    @Override
    public void unregisterClient(String playerName) throws RemoteException {
        clients.remove(playerName);
        System.out.println("Client unregistered: " + playerName);

        // Remove from ObserverManager
        ObserverManager.getInstance(null).removePlayerConnection(playerName);
    }

    @Override
    public void createAndAddCommand(GameMessage message) throws RemoteException {
        // This uses the controller to create and add the command to the command history
        // Exactly as the Socket implementation does
        controller.createAndAddToPileCommand(message);
    }

    // Adapter to make RmiClientCallback work with ObserverManager which expects VirtualViewSocket
    private class RmiClientAdapter implements VirtualViewSocket {
        private final RmiClientCallback rmiClient;

        public RmiClientAdapter(RmiClientCallback rmiClient) {
            this.rmiClient = rmiClient;
        }

        @Override
        public void showUpdate(String jsonMessage) {
            try {
                // Convert JSON string to appropriate update object and send via RMI
                if (jsonMessage.contains("\"currentState\"")) {
                    // It's a state update
                    StateUpdateMessage stateUpdate = serializer.deserializeStateUpdateMessage(jsonMessage);
                    rmiClient.updateState(stateUpdate);
                } else {
                    // It's a game update
                    GameUpdateMessage gameUpdate = serializer.deserializeGameUpdateMessage(jsonMessage);
                    rmiClient.receiveUpdate(gameUpdate);
                }
            } catch (Exception e) {
                reportError("Error processing update: " + e.getMessage());
                System.err.println("Error sending update to client: " + e.getMessage());
            }
        }

        @Override
        public void reportError(String details) {
            try {
                rmiClient.reportError(details);
            } catch (RemoteException e) {
                System.err.println("Error sending error to client: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        try {
            RmiServer server = new RmiServer();
            server.startServer();
            System.out.println("Server is running. Press Ctrl+C to exit.");
        } catch (RemoteException e) {
            System.err.println("Failed to create RMI server: " + e.getMessage());
        }
    }
}