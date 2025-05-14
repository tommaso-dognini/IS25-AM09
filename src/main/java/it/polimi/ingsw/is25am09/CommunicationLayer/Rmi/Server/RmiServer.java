package it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Server;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.Controller.Commands.GameController;
import it.polimi.ingsw.is25am09.Model.Game.ObserverManager;
import it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Client.VirtualServerRmi;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.Serializer;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;

public class RmiServer extends UnicastRemoteObject implements VirtualServerRmi {
    private static final int RMI_PORT = 1099;
    private static final String SERVER_NAME = "GalaxyTruckerRMI";

    private final GameController controller;
    private final Map<String, VirtualViewRmi> clients;

    public RmiServer() throws RemoteException {
        super();
        this.controller = new GameController();
        this.clients = new HashMap<>();
    }

    public void startServer() throws RemoteException {
        try {
            Registry registry = LocateRegistry.createRegistry(RMI_PORT);
            registry.rebind(SERVER_NAME, this);
            System.out.println("RMI Server started on port " + RMI_PORT);
        } catch (RemoteException e) {
            System.err.println("RMI Server startup failed: " + e.getMessage());
        }
    }

    @Override
    public void registerClient(String playerName, VirtualViewRmi clientCallback){
        clients.put(playerName, clientCallback);
        System.out.println("Client registered: " + playerName);

        // Assumendo che ObserverManager ora accetti direttamente RmiClientCallback
        ObserverManager.getInstance(null).addConnection(clientCallback, playerName);
    }

    @Override
    public void unregisterClient(String playerName){
        clients.remove(playerName);
        System.out.println("Client unregistered: " + playerName);

        // Rimuovi dalla gestione observer
        ObserverManager.getInstance(null).removePlayerConnection(playerName);
    }


    @Override
    public void send(GameMessage message){
        // Usa il controller per creare e aggiungere il comando alla command history
        controller.createAndAddToPileCommand(message);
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