//package it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Client;
//
//import it.polimi.ingsw.is25am09.Client.GameCLI;
//import it.polimi.ingsw.is25am09.Client.UI;
//import it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Server.VirtualViewRmi;
//import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
//import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
//import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
//
//import java.rmi.NotBoundException;
//import java.rmi.RemoteException;
//import java.rmi.registry.LocateRegistry;
//import java.rmi.registry.Registry;
//import java.rmi.server.UnicastRemoteObject;
//import java.util.Scanner;
//
//public class RmiClient extends UnicastRemoteObject implements VirtualViewRmi {
//    private static final long serialVersionUID = 1L;
//    private static final int RMI_PORT = 1099;
//    private static final String SERVER_NAME = "GalaxyTruckerRMI";
//
//    private final UI ui;
//    private VirtualServerRmi server;
//    private final String playerName;
//
//    public RmiClient(UI ui, String playerName) throws RemoteException {
//        super();
//        this.ui = ui;
//        this.playerName = playerName;
//    }
//
//    public boolean connectToServer(String serverAddress) {
//        try {
//            Registry registry = LocateRegistry.getRegistry(serverAddress, RMI_PORT);
//            server = (VirtualServerRmi) registry.lookup(SERVER_NAME);
//
//            // Register with the server
//            server.registerClient(playerName, this);
//            System.out.println("Connected to RMI server at " + serverAddress);
//            return true;
//        } catch (RemoteException | NotBoundException e) {
//            System.err.println("Error connecting to RMI server: " + e.getMessage());
//            return false;
//        }
//    }
//
//
//    @Override
//    public void showStateUpdate(StateUpdateMessage stateUpdate){
//        // Update CLI state
//        ui.handleStateUpdate(stateUpdate);
//}
//
//    @Override
//    public void showGameUpdate(GameUpdateMessage update){
//        // Pass update to CLI
//        ui.handleGameUpdate(update);
//    }
//
//
//    public void run() {
//        ui.setServer(server);
//        ui.run();
//    }
//
//    public void execute(GameMessage message) {
//        // Send to server via RMI
//        try {
//            server.execute(message);
//        } catch (RemoteException e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    @Override
//    public void reportError(String details) {
//        // TODO. Attenzione, questo può causare data race con il thread dell'interfaccia o un altro thread!
//        System.err.print("\n[ERROR] " + details + "\n> ");
//    }
//
//    public static void main(String[] args) {
//        Scanner scanner = new Scanner(System.in);
//
//        System.out.print("Enter server address (default: localhost): ");
//        String serverAddress = scanner.nextLine().trim();
//        if (serverAddress.isEmpty()) {
//            serverAddress = "localhost";
//        }
//
//        System.out.print("Enter your name: ");
//        String playerName = scanner.nextLine().trim();
//
//        try {
//            GameCLI cli = new GameCLI();
//
//            RmiClient client = new RmiClient(cli, playerName);
//            if (client.connectToServer(serverAddress)) {
//                client.run();
//            } else {
//                System.err.println("Failed to connect to server");
//            }
//        } catch (RemoteException e) {
//            System.err.println("Error starting client: " + e.getMessage());
//        }
//    }
//}