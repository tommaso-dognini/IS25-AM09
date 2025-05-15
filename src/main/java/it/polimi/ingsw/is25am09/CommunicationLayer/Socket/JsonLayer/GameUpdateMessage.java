package it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class GameUpdateMessage extends GameMessage {
    private String messageType;
    private String description;
    private Map<String, Object> modelUpdates;
    private boolean broadcastToAll;
    private String targetPlayer;

    public GameUpdateMessage() {
        this.modelUpdates = new HashMap<>();
        this.broadcastToAll = true;
    }

    public GameUpdateMessage(String messageType, String description) {
        this.messageType = messageType;
        this.description = description;
        this.modelUpdates = new HashMap<>();
        this.broadcastToAll = true;
    }

    public GameUpdateMessage(String messageType, String description, String targetPlayer) {
        this.messageType = messageType;
        this.description = description;
        this.modelUpdates = new HashMap<>();
        this.broadcastToAll = false;
        this.targetPlayer = targetPlayer;
    }

    public GameUpdateMessage addModelUpdate(String key, Object value) {
        this.modelUpdates.put(key, value);
        return this;
    }

    // Getters e setters
    public String getMessageType() {
        return messageType;
    }

    public String getDescription() {
        return description;
    }

    public Map<String, Object> getModelUpdates() {
        return modelUpdates;
    }

    public boolean isBroadcastToAll() {
        return broadcastToAll;
    }

    public String getTargetPlayer() {
        return targetPlayer;
    }
}