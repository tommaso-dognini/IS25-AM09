package it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Server;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualView;

import java.io.Serializable;
import java.rmi.RemoteException;

/**
 * The interface Virtual view socket.
 */
public interface VirtualViewSocket extends VirtualView, Serializable {

    @Override
    void showStateUpdate(StateUpdateMessage message);

    @Override
    void showGameUpdate(GameUpdateMessage message);

    @Override
    void reportError(String errorDetails);

    @Override
    void ping() throws RemoteException;
}
