package it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Classe che rappresenta un messaggio di aggiornamento dello stato del gioco.
 * Estende GameMessage per poter utilizzare lo stesso sistema di serializzazione.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StateUpdateMessage extends GameMessage {
    private String gameState;
    private String currentPlayer;
    private String currentCard;
    private String currentCardImage;
    private int internalState;

    /**
     * Costruttore di default.
     */
    public StateUpdateMessage() {
        super();
        this.setAction("stateUpdate");
    }

    /**
     * Costruttore con parametri.
     */
    public StateUpdateMessage(String gameState, String currentPlayer, String currentCard, String currentCardImage, int internalState) {
        super();
        this.setAction("stateUpdate");
        this.setMessageId(java.util.UUID.randomUUID().toString());
        this.gameState = gameState;
        this.currentPlayer = currentPlayer;
        this.currentCard = currentCard;
        this.currentCardImage = currentCardImage;
        this.internalState = internalState;
        this.parameters.put("gameState", gameState);
        this.parameters.put("currentPlayer", currentPlayer);
        this.parameters.put("currentCard", currentCard);
        this.parameters.put("internalState", internalState);
    }

    // Getters and setters
    public String getGameState() {
        return gameState;
    }

    public String getCurrentCardImage() {
        return currentCardImage;
    }

    public void setGameState(String gameState) {
        this.gameState = gameState;
    }

    public String getCurrentPlayer() {
        return currentPlayer;
    }

    public void setCurrentPlayer(String currentPlayer) {
        this.currentPlayer = currentPlayer;
    }

    public String getCurrentCard() {
        return currentCard;
    }

    public void setCurrentCard(String currentCard) {
        this.currentCard = currentCard;
    }

    public int getInternalState() {
        return internalState;
    }

    public void setInternalState(int internalState) {
        this.internalState = internalState;
    }

    @Override
    public String toString() {
        return "StateUpdateMessage{" +
                "messageId='" + getMessageId() + '\'' +
                ", action='" + getAction() + '\'' +
                ", gameState='" + gameState + '\'' +
                ", currentPlayer='" + currentPlayer + '\'' +
                ", currentCard='" + currentCard + '\'' +
                ", currentCardImage='" + currentCardImage + '\'' +
                ", internalState=" + internalState +
                '}';
    }
}