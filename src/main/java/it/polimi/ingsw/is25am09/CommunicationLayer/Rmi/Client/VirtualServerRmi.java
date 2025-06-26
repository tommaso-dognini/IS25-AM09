package it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Client;

import it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Server.RmiClientHandler;
import it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Server.VirtualViewRmi;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;

import java.io.Serializable;
import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * The interface Virtual server rmi.
 */
public interface VirtualServerRmi extends Remote, VirtualServer {

    /**
     * Register client.
     *
     * @param playerName     the player name
     * @param clientCallback the client callback
     * @throws RemoteException the remote exception
     */
// Registration and Unregister connection
    void registerClient(String playerName, VirtualViewRmi clientCallback) throws RemoteException;

    /**
     * Unregister client.
     *
     * @param playerName the player name
     * @throws RemoteException the remote exception
     */
    void unregisterClient(String playerName) throws RemoteException;

    // Create and execute command via controller
    @Override
    void execute(GameMessage message) throws RemoteException;

    /**
     * Heartbeat.
     *
     * @param clientId the client id
     * @throws RemoteException the remote exception
     */
    void heartbeat(String clientId) throws RemoteException;


    /**
     * Force unregister client.
     *
     * @param connectionId the connection id
     * @throws RemoteException the remote exception
     */
    public void forceUnregisterClient(String connectionId) throws RemoteException;

}