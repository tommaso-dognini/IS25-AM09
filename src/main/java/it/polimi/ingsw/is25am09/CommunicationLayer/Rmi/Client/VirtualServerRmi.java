package it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Client;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;
import it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Server.VirtualViewRmi;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface VirtualServerRmi extends Remote, VirtualServer{

    // Registration and Unregister connection
    void registerClient(String playerName, VirtualViewRmi clientCallback) throws RemoteException;
    void unregisterClient(String playerName) throws RemoteException;

    // Create and execute command via controller
    @Override
    void execute(GameMessage message) throws RemoteException;

    void heartbeat(String clientId) throws RemoteException;

}