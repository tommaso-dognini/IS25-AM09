package it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Client;

import it.polimi.ingsw.is25am09.Client.GameCLI;
import it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Server.RmiViewRmi;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.Serializer;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Scanner;

public class VirtualServerRmiClient extends UnicastRemoteObject implements VirtualServerRmi {
    private static final int RMI_PORT = 1099;
    private static final String SERVER_NAME = "GalaxyTruckerRMI";

    private final GameCLI cli;
    private RmiViewRmi server;
    private final String playerName;

    public VirtualServerRmiClient(GameCLI cli, String playerName) throws RemoteException {
        super();
        this.cli = cli;
        this.playerName = playerName;
    }

    public boolean connectToServer(String serverAddress) {
        try {
            Registry registry = LocateRegistry.getRegistry(serverAddress, RMI_PORT);
            server = (RmiViewRmi) registry.lookup(SERVER_NAME);

            // Register with the server
            server.registerClient(playerName, this);
            System.out.println("Connected to RMI server at " + serverAddress);
            return true;
        } catch (RemoteException | NotBoundException e) {
            System.err.println("Error connecting to RMI server: " + e.getMessage());
            return false;
        }
    }

    @Override
    public void updateState(StateUpdateMessage stateUpdate) throws RemoteException {
        // Update CLI state
        cli.onGameStateChanged(stateUpdate.getGameState());
        cli.onCurrentPlayerChanged(stateUpdate.getCurrentPlayer());
        cli.onCurrentCardChanged(stateUpdate.getCurrentCard());
        cli.onInternalStateChanged(stateUpdate.getInternalState());
    }

    @Override
    public void receiveUpdate(GameUpdateMessage update) throws RemoteException {
        // Pass update to CLI
        cli.handleGameUpdate(update);
    }

    public void run() {

        cli.setTechnology("rmi");
        cli.setRmiServer(server);
        cli.run();
    }

    @Override
    public void send(GameMessage message) {
        try {
            // Send to server via RMI
            server.createAndAddCommand(message);
        } catch (RemoteException e) {
            System.err.println("RMI error when sending message: " + e.getMessage());
        }
    }


    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter server address (default: localhost): ");
        String serverAddress = scanner.nextLine().trim();
        if (serverAddress.isEmpty()) {
            serverAddress = "localhost";
        }

        System.out.print("Enter your name: ");
        String playerName = scanner.nextLine().trim();

        try {
            GameCLI cli = new GameCLI();

            VirtualServerRmiClient client = new VirtualServerRmiClient(cli, playerName);
            if (client.connectToServer(serverAddress)) {
                client.run();
            } else {
                System.err.println("Failed to connect to server");
            }
        } catch (RemoteException e) {
            System.err.println("Error starting client: " + e.getMessage());
        }
    }
}