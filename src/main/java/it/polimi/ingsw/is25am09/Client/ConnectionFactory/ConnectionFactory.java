package it.polimi.ingsw.is25am09.Client.ConnectionFactory;

import it.polimi.ingsw.is25am09.Client.GameCLI;
import it.polimi.ingsw.is25am09.Client.GameGUI;
import it.polimi.ingsw.is25am09.Client.ServerUpdateQueue;
import it.polimi.ingsw.is25am09.Client.UI;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;

/**
 * Factory for creating connections to the server.
 * This is an interface that defines the methods for creating connections
 * and managing connection resources.
 */
public interface ConnectionFactory {
    /**
     * Creates a connection to the server
     *
     * @param ui The UI interface to connect to the server
     */
    void createConnection(UI ui);

    /**
     * Gets the server update queue for this connection
     * Note: This will return null for CLI connections as they don't use the queue
     *
     * @return The ServerUpdateQueue for this connection (null for CLI)
     */
    ServerUpdateQueue getUpdateQueue();

    /**
     * Closes the connection and releases any resources
     */
    void closeConnection();

    /**
     * Creates a message sender for communicating with the server
     *
     * @return VirtualServer instance for sending messages
     */
    VirtualServer createMessageSender();

    void createGUIConnection(GameGUI gameGUI);

    void createCLIConnection(GameCLI gameCLI);
}