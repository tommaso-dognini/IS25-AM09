package it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * The type State update message.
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
     * Instantiates a new State update message.
     */
    public StateUpdateMessage() {
        super();
        this.setAction("stateUpdate");
    }

    /**
     * Instantiates a new State update message.
     *
     * @param gameState        the game state
     * @param currentPlayer    the current player
     * @param currentCard      the current card
     * @param currentCardImage the current card image
     * @param internalState    the internal state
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

    /**
     * Gets game state.
     *
     * @return the game state
     */
// Getters and setters
    public String getGameState() {
        return gameState;
    }

    /**
     * Gets current card image.
     *
     * @return the current card image
     */
    public String getCurrentCardImage() {
        return currentCardImage;
    }

    /**
     * Sets game state.
     *
     * @param gameState the game state
     */
    public void setGameState(String gameState) {
        this.gameState = gameState;
    }

    /**
     * Gets current player.
     *
     * @return the current player
     */
    public String getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Sets current player.
     *
     * @param currentPlayer the current player
     */
    public void setCurrentPlayer(String currentPlayer) {
        this.currentPlayer = currentPlayer;
    }

    /**
     * Gets current card.
     *
     * @return the current card
     */
    public String getCurrentCard() {
        return currentCard;
    }

    /**
     * Sets current card.
     *
     * @param currentCard the current card
     */
    public void setCurrentCard(String currentCard) {
        this.currentCard = currentCard;
    }

    /**
     * Gets internal state.
     *
     * @return the internal state
     */
    public int getInternalState() {
        return internalState;
    }

    /**
     * Sets internal state.
     *
     * @param internalState the internal state
     */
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