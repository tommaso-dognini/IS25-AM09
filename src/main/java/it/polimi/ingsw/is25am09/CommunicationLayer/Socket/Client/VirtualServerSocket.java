package it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Client;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;

public interface VirtualServerSocket extends VirtualServer {
    public void execute(GameMessage message);
}
