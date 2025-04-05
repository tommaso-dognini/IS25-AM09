package it.polimi.ingsw.is25am09.Rmi.Client;

import it.polimi.ingsw.is25am09.Controller.ControllerInterface;
import it.polimi.ingsw.is25am09.Rmi.Server.VirtualViewRmi;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * This interface represents the remote server for the RMI client.
 * It extends both Remote (for RMI) and ControllerInterface (for MVC)
 */
public interface VirtualServerRmi extends Remote, ControllerInterface {

    /**
     * Connect a client to the server
     *
     * @param client the client to connect
     * @throws RemoteException if a remote communication error occurs
     */
    void connect(VirtualViewRmi client) throws RemoteException;

    /**
     * Disconnect a client from the server
     *
     * @param client the client to disconnect
     * @throws RemoteException if a remote communication error occurs
     */
    void disconnect(VirtualViewRmi client) throws RemoteException;

    /**
     * Example of a game-specific controller method that would be defined in your MVC
     *
     * @param clientId the client ID
     * @param gameAction the game action
     */
    void performGameAction(String clientId, String gameAction);

    // More controller methods as defined in your ControllerInterface
}