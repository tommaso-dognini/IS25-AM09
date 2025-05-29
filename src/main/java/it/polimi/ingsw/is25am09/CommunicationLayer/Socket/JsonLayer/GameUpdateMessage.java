package it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer;

import java.util.HashMap;
import java.util.Map;

/**
 * The type Game update message.
 */
public class GameUpdateMessage extends GameMessage {
    private String messageType;
    private String description;
    private Map<String, Object> modelUpdates;
    private boolean broadcastToAll;
    private String targetPlayer;

    /**
     * Instantiates a new Game update message.
     */
    public GameUpdateMessage() {
        this.modelUpdates = new HashMap<>();
        this.broadcastToAll = true;
    }

    /**
     * Instantiates a new Game update message.
     *
     * @param messageType the message type
     * @param description the description
     */
    public GameUpdateMessage(String messageType, String description) {
        this.messageType = messageType;
        this.description = description;
        this.modelUpdates = new HashMap<>();
        this.broadcastToAll = true;
    }

    /**
     * Instantiates a new Game update message.
     *
     * @param messageType  the message type
     * @param description  the description
     * @param targetPlayer the target player
     */
    public GameUpdateMessage(String messageType, String description, String targetPlayer) {
        this.messageType = messageType;
        this.description = description;
        this.modelUpdates = new HashMap<>();
        this.broadcastToAll = false;
        this.targetPlayer = targetPlayer;
    }

    /**
     * Add model update game update message.
     *
     * @param key   the key
     * @param value the value
     * @return the game update message
     */
    public GameUpdateMessage addModelUpdate(String key, Object value) {
        this.modelUpdates.put(key, value);
        return this;
    }

    /**
     * Gets message type.
     *
     * @return the message type
     */
// Getters e setters
    public String getMessageType() {
        return messageType;
    }

    /**
     * Gets description.
     *
     * @return the description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Gets model updates.
     *
     * @return the model updates
     */
    public Map<String, Object> getModelUpdates() {
        return modelUpdates;
    }

    /**
     * Is broadcast to all boolean.
     *
     * @return the boolean
     */
    public boolean isBroadcastToAll() {
        return broadcastToAll;
    }

    /**
     * Gets target player.
     *
     * @return the target player
     */
    public String getTargetPlayer() {
        return targetPlayer;
    }
}