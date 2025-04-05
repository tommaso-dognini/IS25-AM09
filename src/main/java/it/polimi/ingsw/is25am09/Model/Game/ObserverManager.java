package it.polimi.ingsw.is25am09.Model.Game;

import java.util.ArrayList;
import java.util.List;

public class ObserverManager implements ObservableInterface {
    private final List<ObserverInterface> observers = new ArrayList<>();

    private String currentState;
    private String currentPlayer;
    private String currentCard;
    private int internalState;

    // Singleton pattern per il ObserverManager
    private static ObserverManager instance;

    private ObserverManager() {
        this.currentState = "WAITING";
        this.currentPlayer = "";
        this.currentCard = "";
        this.internalState = 0;
    }

    public static synchronized ObserverManager getInstance() {
        if (instance == null) {
            instance = new ObserverManager();
        }
        return instance;
    }

    private String stateToString(State state) {
        if (state == null) return "UNKNOWN";

        // Ottieni il nome della classe senza il package
        String className = state.getClass().getSimpleName();

        // Rimuovi "State" dal nome della classe
        if (className.endsWith("State")) {
            className = className.substring(0, className.length() - "State".length());
        }

        // Converti in maiuscolo per convenzione degli enum/costanti
        return className.toUpperCase();
    }

    @Override
    public void addObserver(ObserverInterface observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(ObserverInterface observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyGameStateChanged(State newState) {
        this.currentState = stateToString(newState);
        for (ObserverInterface observer : observers) {
            observer.onGameStateChanged(newState);
        }
    }

    @Override
    public void notifyCurrentPlayerChanged(String newPlayer) {
        this.currentPlayer = newPlayer;
        for (ObserverInterface observer : observers) {
            observer.onCurrentPlayerChanged(newPlayer);
        }
    }

    @Override
    public void notifyCurrentCardChanged(String newCard) {
        this.currentCard = newCard;
        for (ObserverInterface observer : observers) {
            observer.onCurrentCardChanged(newCard);
        }
    }

    @Override
    public void notifyInternalStateChanged(int newInternalState) {
        this.internalState = newInternalState;
        for (ObserverInterface observer : observers) {
            observer.onInternalStateChanged(newInternalState);
        }
    }

    // Metodi per aggiornare lo stato dall'esterno (es. dal server)
    public void updateGameState(State newState) {
        String stateString = stateToString(newState);
        if (!this.currentState.equals(stateString)) {
            notifyGameStateChanged(newState);
        }
    }

    public void updateCurrentPlayer(String newPlayer) {
        if (!this.currentPlayer.equals(newPlayer)) {
            notifyCurrentPlayerChanged(newPlayer);
        }
    }

    public void updateCurrentCard(String newCard) {
        if (!this.currentCard.equals(newCard)) {
            notifyCurrentCardChanged(newCard);
        }
    }

    public void updateInternalState(int newInternalState) {
        if (this.internalState != newInternalState) {
            notifyInternalStateChanged(newInternalState);
        }
    }

    // Metodi per ottenere lo stato corrente
    public String getCurrentState() {
        return currentState;
    }

    public String getCurrentPlayer() {
        return currentPlayer;
    }

    public String getCurrentCard() {
        return currentCard;
    }

    public int getInternalState() {
        return internalState;
    }

    // Metodo di utilità per aggiornare tutti gli stati in una volta
    public void updateAllStates(State state, String player, String card, int internal) {
        updateGameState(state);
        updateCurrentPlayer(player);
        updateCurrentCard(card);
        updateInternalState(internal);
    }
}