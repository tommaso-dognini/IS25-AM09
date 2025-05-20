package it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Server;

import it.polimi.ingsw.is25am09.Controller.Commands.GameController;
import it.polimi.ingsw.is25am09.Model.Game.ObserverManager;
import it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Client.VirtualServerRmi;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;


import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;

public class RmiServer extends UnicastRemoteObject implements VirtualServerRmi {
    private static final long serialVersionUID = 1L;
    private static final int RMI_PORT = 1099;
    private static final String SERVER_NAME = "GalaxyTruckerRMI";

    private final GameController controller;
    private final Map<String, VirtualViewRmi> clients;

    public RmiServer(GameController gameController) throws RemoteException {
        super();
        this.controller = gameController; // Usa l'istanza passata
        this.clients = new HashMap<>();
    }

    public void startServer() throws RemoteException {
        try {
            Registry registry = LocateRegistry.createRegistry(RMI_PORT);
            registry.rebind(SERVER_NAME, this);
            System.out.println("RMI Server started on port " + RMI_PORT);
        } catch (RemoteException e) {
            System.err.println("RMI Server startup failed: " + e.getMessage());
            throw e;
        }
    }

    @Override
    public void registerClient(String playerName, VirtualViewRmi clientCallback){
        clients.put(playerName, clientCallback);
        System.out.println("Client registered: " + playerName);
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
        if ("addPlayer".equals(message.getAction())) {
            String playerName = message.getPlayerName();
            VirtualViewRmi callback = clients.get(playerName);
            if (callback != null) {
                controller.associateConnectionWithPlayer(playerName, callback);
            }
        }

        // Usa il controller per creare e aggiungere il comando alla command history
        controller.createAndAddToPileCommand(message);
    }
}