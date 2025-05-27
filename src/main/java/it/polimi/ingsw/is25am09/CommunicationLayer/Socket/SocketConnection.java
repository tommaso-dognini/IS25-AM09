package it.polimi.ingsw.is25am09.CommunicationLayer.Socket;

/**
 * Interface for socket-based communication connections.
 * Provides methods for sending messages over socket connections.
 */
public interface SocketConnection {
    
    /**
     * Sends a message through the socket connection.
     * @param message the message to execute
     * @throws Exception if the message cannot be sent
     */
    void sendMessage(String message) throws Exception;
}
