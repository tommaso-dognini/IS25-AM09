package it.polimi.ingsw.is25am09.Socket.Server;

public interface VirtualViewSocket {

    public void showUpdate(String jsonMessage);

    public void reportError(String details);
}

