package it.polimi.ingsw.is25am09.CommunicationLayer;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;

import java.io.Serializable;
import java.rmi.RemoteException;

/**
 * The interface Virtual server.
 */
public interface VirtualServer extends Serializable {

    /**
     * Execute.
     *
     * @param message the message
     * @throws RemoteException the remote exception
     */
    void execute(GameMessage message) throws RemoteException;
}
