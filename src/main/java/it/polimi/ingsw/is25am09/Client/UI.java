package it.polimi.ingsw.is25am09.Client;

import it.polimi.ingsw.is25am09.Client.ConnectionFactory.ConnectionFactory;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualServer;

public interface UI {
    default void initialize(ConnectionFactory connectionFactory) {
        // Default empty implementation for CLI
    }

    void setServer(VirtualServer server);

    void run();

    void handleStateUpdate(StateUpdateMessage stateUpdate);

    void createConnectionWith(ConnectionFactory factory);

    void handleGameUpdate(GameUpdateMessage gameUpdate);

    void reportError(String errorMessage);
}