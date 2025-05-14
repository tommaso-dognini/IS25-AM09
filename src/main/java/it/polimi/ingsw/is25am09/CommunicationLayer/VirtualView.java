package it.polimi.ingsw.is25am09.CommunicationLayer;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;

public interface VirtualView<T>{

    void showUpdate(T message);

    void reportError(T errorDetails);

}
