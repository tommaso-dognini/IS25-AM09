//package it.polimi.ingsw.is25am09.Rmi.Server;
//
//import it.polimi.ingsw.is25am09.Controller.Commands.GameController;
//import it.polimi.ingsw.is25am09.Model.Game.ObserverManager;
//import it.polimi.ingsw.is25am09.Rmi.Client.RmiClientCallback;
//import it.polimi.ingsw.is25am09.Rmi.Server.RmiServerInterface;
//import it.polimi.ingsw.is25am09.Socket.JsonLayer.GameMessage;
//
//import java.rmi.RemoteException;
//import java.rmi.registry.LocateRegistry;
//import java.rmi.registry.Registry;
//import java.rmi.server.UnicastRemoteObject;
//import java.util.HashMap;
//import java.util.Map;
//
//public class RmiServer extends UnicastRemoteObject implements RmiServerInterface {
//    private static final int RMI_PORT = 1099;
//    private static final String SERVER_NAME = "GalaxyTruckerRMI";
//
//    private final GameController controller;
//    private final Map<String, RmiClientCallback> clients;
//
//    public RmiServer() throws RemoteException {
//        super();
//        this.controller = new GameController();
//        this.clients = new HashMap<>();
//    }
//
//    public void startServer() {
//        try {
//            Registry registry = LocateRegistry.createRegistry(RMI_PORT);
//            registry.rebind(SERVER_NAME, this);
//            System.out.println("RMI Server started on port " + RMI_PORT);
//        } catch (RemoteException e) {
//            System.err.println("RMI Server startup failed: " + e.getMessage());
//        }
//    }
//
//    @Override
//    public void registerClient(String playerName, RmiClientCallback clientCallback) throws RemoteException {
//        clients.put(playerName, clientCallback);
//        System.out.println("Client registered: " + playerName);
//
//        // Assumendo che ObserverManager ora accetti direttamente RmiClientCallback
//        ObserverManager.getInstance(null).addConnection(clientCallback, playerName);
//    }
//
//    @Override
//    public void unregisterClient(String playerName) throws RemoteException {
//        clients.remove(playerName);
//        System.out.println("Client unregistered: " + playerName);
//
//        // Rimuovi dalla gestione observer
//        ObserverManager.getInstance(null).removePlayerConnection(playerName);
//    }
//
//    @Override
//    public void createAndAddCommand(GameMessage message) throws RemoteException {
//        // Usa il controller per creare e aggiungere il comando alla command history
//        controller.createAndAddToPileCommand(message);
//    }
//
//    public static void main(String[] args) {
//        try {
//            RmiServer server = new RmiServer();
//            server.startServer();
//            System.out.println("Server is running. Press Ctrl+C to exit.");
//        } catch (RemoteException e) {
//            System.err.println("Failed to create RMI server: " + e.getMessage());
//        }
//    }
//}