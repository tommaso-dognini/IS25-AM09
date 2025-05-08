package it.polimi.ingsw.is25am09.CommunicationLayer.Socket;

public interface SocketConnection {
    void sendMessage(String message) throws Exception;
}
