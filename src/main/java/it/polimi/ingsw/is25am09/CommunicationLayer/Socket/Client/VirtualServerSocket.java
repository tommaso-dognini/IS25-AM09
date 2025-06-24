package it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Client;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;

import java.io.Serializable;

/**
 * The interface Virtual server socket.
 */
public interface VirtualServerSocket extends VirtualServer, Serializable {
    public void execute(GameMessage message);
}
