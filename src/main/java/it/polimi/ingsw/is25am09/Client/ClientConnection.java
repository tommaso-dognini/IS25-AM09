package it.polimi.ingsw.is25am09.Client;

import java.rmi.RemoteException;

public interface ClientConnection {
    void showUpdate(Object update);
    void reportError(String details) throws  RemoteException;
    String getPlayerName() throws RemoteException;
}
