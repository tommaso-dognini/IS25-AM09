package it.polimi.ingsw.is25am09.Socket.JsonLayer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import it.polimi.ingsw.is25am09.Model.Player.Player;

import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GameMessage {
    private String messageId;                 // ID univoco del messaggio
    private String originalMessageId;         // ID del messaggio a cui questo risponde (per risposte)
    private MessageType messageType;          // Tipo di messaggio
    private String action;                    // Nome dell'azione (per ACTION)
    private String playerName;                    // Giocatore che esegue l'azione
    private Map<String, Object> parameters;   // Parametri dell'azione
    private Boolean success;                  // Flag di successo (per RESPONSE)
    private String message;                   // Messaggio descrittivo
    private Object result;                    // Risultato dell'azione (per RESPONSE)
    private String errorCode;                 // Codice di errore (per ERROR)
    private Object gameState;                 // Stato del gioco (per UPDATE)

    /**
     * Costruttore di default.
     */
    public GameMessage() {
    }

    // Getters and setters

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getOriginalMessageId() {
        return originalMessageId;
    }

    public void setOriginalMessageId(String originalMessageId) {
        this.originalMessageId = originalMessageId;
    }

    public MessageType getMessageType() {
        return messageType;
    }

    public void setMessageType(MessageType messageType) {
        this.messageType = messageType;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public Map<String, Object> getParameters() {
        return parameters;
    }

    public void setParameters(Map<String, Object> parameters) {
        this.parameters = parameters;
    }

    public Boolean isSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getResult() {
        return result;
    }

    public void setResult(Object result) {
        this.result = result;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public Object getGameState() {
        return gameState;
    }

    public void setGameState(Object gameState) {
        this.gameState = gameState;
    }

    public int getIntParameter(String key) {
        Object value = parameters.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        } else if (value instanceof String) {
            return Integer.parseInt((String) value);
        }
        throw new ClassCastException("Parametro " + key + " non è convertibile in intero");
    }

    public boolean getBooleanParameter(String key) {
        Object value = parameters.get(key);
        if (value instanceof Boolean) {
            return (Boolean) value;
        } else if (value instanceof String) {
            return Boolean.parseBoolean((String) value);
        }
        throw new ClassCastException("Parametro " + key + " non è convertibile in booleano");
    }

    public String getStringParameter(String key) {
        Object value = parameters.get(key);
        return value.toString();
    }

    @Override
    public String toString() {
        return "GameMessage{" +
                "messageId='" + messageId + '\'' +
                ", messageType=" + messageType +
                ", action='" + action + '\'' +
                ", playerName='" + playerName + '\'' +
                '}';
    }
}

