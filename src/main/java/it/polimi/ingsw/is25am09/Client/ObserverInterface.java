package it.polimi.ingsw.is25am09.Client;

public interface ObserverInterface {
    void onGameStateChanged(String newState);
    void onCurrentPlayerChanged(String newPlayer);
    void onCurrentCardChanged(String newCard);
    void onInternalStateChanged(int newInternalState);
}
