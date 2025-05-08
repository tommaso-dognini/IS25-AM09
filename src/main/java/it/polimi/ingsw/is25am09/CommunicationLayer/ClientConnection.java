package it.polimi.ingsw.is25am09.CommunicationLayer;

public interface ClientConnection<T> {

    void showUpdate(T message);

    void reportError(T errorDetails);

}
