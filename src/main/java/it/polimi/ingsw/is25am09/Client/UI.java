package it.polimi.ingsw.is25am09.Client;

import it.polimi.ingsw.is25am09.Client.ConnectionFactory.ConnectionFactory;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;

/**
 * The interface Ui.
 */
public interface UI {
    /**
     * Initialize.
     *
     * @param connectionFactory the connection factory
     */
    default void initialize(ConnectionFactory connectionFactory) {
        // Default empty implementation for CLI
    }

    /**
     * Sets server.
     *
     * @param server the server
     */
    void setServer(VirtualServer server);

    /**
     * Run.
     */
    void run();

    /**
     * Handle state update.
     *
     * @param stateUpdate the state update
     */
    void handleStateUpdate(StateUpdateMessage stateUpdate);

    /**
     * Create connection with.
     *
     * @param factory the factory
     */
    void createConnectionWith(ConnectionFactory factory);

    /**
     * Handle game update.
     *
     * @param gameUpdate the game update
     */
    void handleGameUpdate(GameUpdateMessage gameUpdate);

    /**
     * Report error.
     *
     * @param errorMessage the error message
     */
    void reportError(String errorMessage);
}