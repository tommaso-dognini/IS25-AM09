package it.polimi.ingsw.is25am09.CommunicationLayer;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;

import java.rmi.RemoteException;

/**
 * Virtual server interface for abstracting communication technology.
 * Provides a unified interface for sending messages regardless of the underlying
 * communication protocol (Socket or RMI).
 */
public interface VirtualServer{
    
    /**
     * Sends a game message to the server.
     * @param message the game message to send
     * @throws RemoteException if the communication fails
     */
    void send(GameMessage message) throws RemoteException;
}
