package it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Server;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualView;

import java.rmi.RemoteException;

public interface VirtualViewSocket extends VirtualView{

    @Override
    void showStateUpdate(StateUpdateMessage message);

    @Override
    void showGameUpdate(GameUpdateMessage message);

    @Override
    void reportError(String errorDetails);

    @Override
    void ping() throws RemoteException;
}
