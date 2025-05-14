package it.polimi.ingsw.is25am09.CommunicationLayer;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;

import java.rmi.RemoteException;

public interface VirtualServer<T, U, V> {
     void updateState(T stateUpdate) throws RemoteException;
     void receiveUpdate(U update) throws RemoteException;
     void send(V message) throws RemoteException;

}
