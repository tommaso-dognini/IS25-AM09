package it.polimi.ingsw.is25am09.CommunicationLayer;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;

import java.io.Serializable;
import java.rmi.RemoteException;

/**
 * The interface Virtual view.
 */
public interface VirtualView extends Serializable {

    /**
     * Show state update.
     *
     * @param message the message
     * @throws RemoteException the remote exception
     */
    void showStateUpdate(StateUpdateMessage message) throws RemoteException;

    /**
     * Show game update.
     *
     * @param message the message
     * @throws RemoteException the remote exception
     */
    void showGameUpdate(GameUpdateMessage message) throws RemoteException;

    /**
     * Report error.
     *
     * @param errorDetails the error details
     * @throws RemoteException the remote exception
     */
    void reportError(String errorDetails) throws RemoteException;

    /**
     * Ping.
     *
     * @throws RemoteException the remote exception
     */
    void ping() throws RemoteException;
}
