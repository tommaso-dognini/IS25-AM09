package it.polimi.ingsw.is25am09.CommunicationLayer;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;

import java.rmi.RemoteException;

/**
 * Virtual view interface for client-side communication abstraction.
 * Provides methods for receiving updates from the server regardless of the
 * underlying communication technology (Socket or RMI).
 */
public interface VirtualView{

    /**
     * Displays a state update from the server.
     * @param message the state update message to show
     * @throws RemoteException if communication fails
     */
    void showStateUpdate(StateUpdateMessage message) throws RemoteException;
    
    /**
     * Displays a game update from the server.
     * @param message the game update message to show
     * @throws RemoteException if communication fails
     */
    void showGameUpdate(GameUpdateMessage message) throws RemoteException;
    
    /**
     * Reports an error to the client.
     * @param errorDetails description of the error
     * @throws RemoteException if communication fails
     */
    void reportError(String errorDetails) throws RemoteException;

    /**
     * Ping method to test connection availability.
     * @throws RemoteException if communication fails
     */
    void ping() throws RemoteException;
}
