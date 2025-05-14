package it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Server;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Client.VirtualServerRmi;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualView;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface VirtualViewRmi extends Remote, VirtualView {
    // Registration and Unregister connection
    void registerClient(String playerName, VirtualServerRmi clientCallback) throws RemoteException;
    void unregisterClient(String playerName) throws RemoteException;

    // Create and execute command via controller
    void createAndAddCommand(GameMessage message) throws RemoteException;

    // server to client messages
    void showStateUpdate(StateUpdateMessage message);
    void showGameUpdate(GameUpdateMessage message);
    void reportError(String errorDetails);
}