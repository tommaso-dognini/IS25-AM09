package it.polimi.ingsw.is25am09.Client.ConnectionFactory;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import it.polimi.ingsw.is25am09.Client.ServerUpdateQueue;

/**
 * Factory for creating connections to the server.
 * This is an interface that defines the methods for creating connections
 * and managing connection resources.
 */
public interface ConnectionFactory {
    /**
     * Creates a connection to the server
     *
     * @param gameGUI The game GUI to connect to the server
     */
    void createConnection(GameGUI gameGUI);

    /**
     * Gets the server update queue for this connection
     *
     * @return The ServerUpdateQueue for this connection
     */
    ServerUpdateQueue getUpdateQueue();

    /**
     * Closes the connection and releases any resources
     */
    void closeConnection();
}