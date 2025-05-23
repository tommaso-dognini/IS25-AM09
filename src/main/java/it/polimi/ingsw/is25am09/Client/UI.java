package it.polimi.ingsw.is25am09.Client;

import it.polimi.ingsw.is25am09.Client.ConnectionFactory.ConnectionFactory;
import it.polimi.ingsw.is25am09.Client.ConnectionFactory.RmiConnectionFactory;
import it.polimi.ingsw.is25am09.Client.ConnectionFactory.SocketConnectionFactory;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;

/**
 * Common interface for both GUI and CLI user interfaces
 */
public interface UI {
    /**
     * Initialize the UI with a connection factory
     * @param connectionFactory The connection factory to use
     */
    default void initialize(ConnectionFactory connectionFactory) {
        // Default empty implementation for CLI
    }

    /**
     * Set the server communication handler
     * @param server The virtual server for sending messages
     */
    void setServer(VirtualServer server);

    /**
     * Run the UI main loop
     */
    void run();

    /**
     * Handle state updates from the server
     * @param stateUpdate The state update message
     */
    void handleStateUpdate(StateUpdateMessage stateUpdate);

    void createConnectionWith(ConnectionFactory factory);

    /**
     * Handle game updates from the server
     * @param gameUpdate The game update message
     */
    void handleGameUpdate(GameUpdateMessage gameUpdate);

    /**
     * Report an error to the user
     * @param errorMessage The error message to display
     */
    void reportError(String errorMessage);
}