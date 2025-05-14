package it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Server;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Client.VirtualServerRmi;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualView;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface VirtualViewRmi extends Remote, VirtualView {

    // server to client messages
    void showStateUpdate(StateUpdateMessage message) throws RemoteException;
    void showGameUpdate(GameUpdateMessage message) throws RemoteException;
    void reportError(String errorDetails) throws RemoteException;
}