package it.polimi.ingsw.is25am09.Model.Game;

public interface ObserverInterface {
    void onGameStateChanged(State newState);
    void onCurrentPlayerChanged(String newPlayer);
    void onCurrentCardChanged(String newCard);
    void onInternalStateChanged(int newInternalState);
}
