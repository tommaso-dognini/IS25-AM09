package it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Client;

import it.polimi.ingsw.is25am09.CommunicationLayer.ClientConnection;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface RmiClientCallback extends Remote, ClientConnection {
    void updateState(StateUpdateMessage stateUpdate) throws RemoteException;
    void receiveUpdate(GameUpdateMessage update) throws RemoteException;
    String getPlayerName();
}