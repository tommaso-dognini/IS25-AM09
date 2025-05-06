package it.polimi.ingsw.is25am09.Rmi.Client;

import it.polimi.ingsw.is25am09.Client.ClientConnection;
import it.polimi.ingsw.is25am09.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.Socket.JsonLayer.StateUpdateMessage;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface RmiClientCallback extends Remote, ClientConnection {
    void updateState(StateUpdateMessage stateUpdate) throws RemoteException;
    void receiveUpdate(GameUpdateMessage update) throws RemoteException;
    void reportError(String errorMessage) throws RemoteException;
    String getPlayerName() throws RemoteException;
}