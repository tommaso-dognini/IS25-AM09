package it.polimi.ingsw.is25am09.Rmi.Client;

import it.polimi.ingsw.is25am09.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.Socket.JsonLayer.StateUpdateMessage;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface RmiClientCallback extends Remote {
    // Receive state updates
    void updateState(StateUpdateMessage stateUpdate) throws RemoteException;

    // Receive game updates
    void receiveUpdate(GameUpdateMessage update) throws RemoteException;

    // Error handling
    void reportError(String errorMessage) throws RemoteException;

    // Get player name
    String getPlayerName() throws RemoteException;
}