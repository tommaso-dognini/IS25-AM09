package it.polimi.ingsw.is25am09.CommunicationLayer;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;

import java.rmi.RemoteException;

public interface VirtualView{

    void showStateUpdate(StateUpdateMessage message) throws RemoteException;
    void showGameUpdate(GameUpdateMessage message) throws RemoteException;
    void reportError(String errorDetails) throws RemoteException;

    void ping() throws RemoteException;
}
