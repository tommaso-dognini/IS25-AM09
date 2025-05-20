package it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Server;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.StateUpdateMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualView;

public interface VirtualViewSocket extends VirtualView{

    void showStateUpdate(StateUpdateMessage message);
    void showGameUpdate(GameUpdateMessage message);
    void reportError(String errorDetails);
}
