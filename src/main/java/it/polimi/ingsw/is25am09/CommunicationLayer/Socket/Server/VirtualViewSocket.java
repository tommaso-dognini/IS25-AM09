package it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Server;

import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualView;

public interface VirtualViewSocket extends VirtualView<String> {

    void showUpdate(String message);

    void reportError(String errorDetails);
}
