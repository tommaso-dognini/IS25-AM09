package it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Server;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Client.VirtualServerRmi;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface RmiViewRmi extends Remote {
    // Registration and connection
    void registerClient(String playerName, VirtualServerRmi clientCallback) throws RemoteException;
    void unregisterClient(String playerName) throws RemoteException;

    // Create and execute command via controller
    void createAndAddCommand(GameMessage message) throws RemoteException;
}