package it.polimi.ingsw.is25am09.Client.ConnectionFactory;

import it.polimi.ingsw.is25am09.Client.*;
import it.polimi.ingsw.is25am09.Client.GUI.GameGUI;
import it.polimi.ingsw.is25am09.Client.GUI.ServerUpdateQueue;
import it.polimi.ingsw.is25am09.Client.TUI.GameTUI;
import it.polimi.ingsw.is25am09.Client.TUI.ServerUpdateListener;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;

/**
 * The interface Connection factory.
 */
public interface ConnectionFactory {
    /**
     * Create connection.
     *
     * @param ui the ui
     */
    void createConnection(UI ui);

    /**
     * Gets update queue.
     *
     * @return the update queue
     */
    ServerUpdateQueue getUpdateQueue();

    /**
     * Gets update listener.
     *
     * @return the update listener
     */
    ServerUpdateListener getUpdateListener();

    /**
     * Close connection.
     */
    void closeConnection();

    /**
     * Create message sender virtual server.
     *
     * @return the virtual server
     */
    VirtualServer createMessageSender();

    /**
     * Create gui connection.
     *
     * @param gameGUI the game gui
     */
    void createGUIConnection(GameGUI gameGUI);

    /**
     * Create cli connection.
     *
     * @param gameTUI the game tui
     */
    void createCLIConnection(GameTUI gameTUI);
}