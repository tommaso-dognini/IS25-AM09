package it.polimi.ingsw.is25am09.Socket.Client;

import it.polimi.ingsw.is25am09.Socket.JsonLayer.GameMessage;

public interface VirtualServerSocket {
    public void add(Integer number);

    public void send(GameMessage message);

    public void reset();
}
