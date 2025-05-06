package it.polimi.ingsw.is25am09.Client;

public interface ClientConnection {
    void showUpdate(Object update);
    void reportError(String details);
    String getPlayerName();
}
