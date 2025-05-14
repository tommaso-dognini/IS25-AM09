package it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Client;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface VirtualServerRmi extends Remote, VirtualServer<StateUpdateMessage, GameUpdateMessage, GameMessage> {
    void updateState(StateUpdateMessage stateUpdate) throws RemoteException;
    void receiveUpdate(GameUpdateMessage update) throws RemoteException;
    void send(GameMessage message) throws RemoteException;
}