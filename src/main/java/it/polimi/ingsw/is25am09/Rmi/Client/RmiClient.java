package it.polimi.ingsw.is25am09.Rmi.Client;

import it.polimi.ingsw.is25am09.Rmi.Server.VirtualViewRmi;
import it.polimi.ingsw.is25am09.View.ViewInterface;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

public class RmiClient extends UnicastRemoteObject implements VirtualViewRmi {

    private static final int RMI_PORT = 1099;
    private static final String SERVER_NAME = "MyServerRMI";

    private final ViewInterface localView;
    private VirtualServerRmi serverStub;

    public RmiClient(ViewInterface localView) throws RemoteException {
        super();
        this.localView = localView;
    }

    /**
     * Connect to the RMI server
     *
     * @param serverAddress the address of the server
     * @return true if connection is successful, false otherwise
     */
    public boolean connectToServer(String serverAddress) {
        try {
            Registry registry = LocateRegistry.getRegistry(serverAddress, RMI_PORT);
            serverStub = (VirtualServerRmi) registry.lookup(SERVER_NAME);

            // Register this client with the server
            serverStub.connect(this);
            System.out.println("Connected to RMI server at " + serverAddress);
            return true;
        } catch (RemoteException | NotBoundException e) {
            System.err.println("Error connecting to RMI server: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Get the server stub to interact with the server
     *
     * @return the server stub
     */
    public VirtualServerRmi getServerStub() {
        return serverStub;
    }

    @Override
    public void showUpdate(Integer number) throws RemoteException {
        System.out.println("Received update from server: " + number);
        // Delegate to local view if needed
        // localView.handleUpdate(number);
    }

    @Override
    public void reportError(String details) throws RemoteException {
        System.err.println("Error reported from server: " + details);
        // Delegate to local view if needed
        // localView.handleError(details);
    }

    @Override
    public void updateGameState(String gameState) {
        System.out.println("Game state updated: " + gameState);
        // Delegate to the local view
        localView.updateGameState(gameState);
    }

    @Override
    public void notifyPlayerAction(String playerId, String action) {
        System.out.println("Player " + playerId + " performed action: " + action);
        // Delegate to the local view
        localView.notifyPlayerAction(playerId, action);
    }

    @Override
    public void notifyGameStart() {
        System.out.println("Game has started");
        // Delegate to the local view
        localView.notifyGameStart();
    }

    @Override
    public void notifyGameEnd(String winner) {
        System.out.println("Game has ended. Winner: " + (winner != null ? winner : "None"));
        // Delegate to the local view
        localView.notifyGameEnd(winner);
    }
}