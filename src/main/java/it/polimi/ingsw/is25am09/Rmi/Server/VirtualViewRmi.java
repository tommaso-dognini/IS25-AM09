package it.polimi.ingsw.is25am09.Rmi.Server;
import it.polimi.ingsw.is25am09.View.ViewInterface;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * This interface represents the remote view for the RMI server.
 * It extends both Remote (for RMI) and ViewInterface (for MVC)
 */
public interface VirtualViewRmi extends Remote, ViewInterface {
    /**
     * This method is used to show a numeric update to the client.
     *
     * @param number the number to be shown
     * @throws RemoteException if a remote communication error occurs
     */
    void showUpdate(Integer number) throws RemoteException;

    /**
     * This method is used to report an error to the client.
     *
     * @param details the details of the error
     * @throws RemoteException if a remote communication error occurs
     */
    void reportError(String details) throws RemoteException;

    /**
     * This method is used to update the game state for the client.
     *
     * @param gameState the new game state
     */
    void updateGameState(String gameState);

    /**
     * This method is used to notify the client of another player's action.
     *
     * @param playerId the ID of the player who performed the action
     * @param action the action performed
     */
    void notifyPlayerAction(String playerId, String action);

    // More view methods as defined in your ViewInterface
}