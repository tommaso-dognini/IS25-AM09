package it.polimi.ingsw.is25am09.Model.Game;

public interface ObservableInterface {
    void addObserver(ObserverInterface observer);
    void removeObserver(ObserverInterface observer);
    void notifyGameStateChanged(String newState);
    void notifyCurrentPlayerChanged(String newPlayer);
    void notifyCurrentCardChanged(String newCard);
    void notifyInternalStateChanged(int newInternalState);
}
