package it.polimi.ingsw.is25am09.Client.ConnectionFactory;

import it.polimi.ingsw.is25am09.Client.GameCLI;
import it.polimi.ingsw.is25am09.Client.GameGUI;
import it.polimi.ingsw.is25am09.Client.ServerUpdateQueue;
import it.polimi.ingsw.is25am09.Client.UI;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;

public interface ConnectionFactory {
    void createConnection(UI ui);

    ServerUpdateQueue getUpdateQueue();

    void closeConnection();

    VirtualServer createMessageSender();

    void createGUIConnection(GameGUI gameGUI);

    void createCLIConnection(GameCLI gameCLI);
}