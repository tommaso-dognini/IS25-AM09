package it.polimi.ingsw.is25am09.Client.ConnectionFactory;

import it.polimi.ingsw.is25am09.Client.*;
import it.polimi.ingsw.is25am09.Client.GUI.GameGUI;
import it.polimi.ingsw.is25am09.Client.GUI.ServerUpdateQueue;
import it.polimi.ingsw.is25am09.Client.TUI.GameTUI;
import it.polimi.ingsw.is25am09.Client.TUI.ServerUpdateListener;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;

public interface ConnectionFactory {
    void createConnection(UI ui);

    ServerUpdateQueue getUpdateQueue();

    ServerUpdateListener getUpdateListener();

    void closeConnection();

    VirtualServer createMessageSender();

    void createGUIConnection(GameGUI gameGUI);

    void createCLIConnection(GameTUI gameTUI);
}