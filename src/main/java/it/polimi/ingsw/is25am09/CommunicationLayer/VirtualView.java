package it.polimi.ingsw.is25am09.CommunicationLayer;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;

public interface VirtualView{

    void showStateUpdate(StateUpdateMessage message);
    void showGameUpdate(GameUpdateMessage message);
    void reportError(String errorDetails);

}
