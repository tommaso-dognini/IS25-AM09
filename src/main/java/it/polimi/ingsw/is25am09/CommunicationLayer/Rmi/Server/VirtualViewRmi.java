package it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Server;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Client.VirtualServerRmi;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualView;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface VirtualViewRmi extends Remote, VirtualView {

    // server to client messages
    @Override
    void showStateUpdate(StateUpdateMessage message) throws RemoteException;
    @Override
    void showGameUpdate(GameUpdateMessage message) throws RemoteException;
    @Override
    void reportError(String errorDetails) throws RemoteException;

    @Override
    void ping() throws RemoteException;

    /**
     * Called when a player's name is accepted by the game.
     * This triggers the removal from lobby and movement to the game.
     *
     * @param playerName the accepted player name
     * @throws RemoteException if remote call fails
     */
    void onPlayerNameAccepted(String playerName) throws RemoteException;

    /**
     * Called when a player's name is rejected by the game.
     * The client remains in lobby and can try again with a different name.
     *
     * @param playerName the rejected player name
     * @param reason the reason for rejection
     * @throws RemoteException if remote call fails
     */
    void onPlayerNameRejected(String playerName, String reason) throws RemoteException;
}