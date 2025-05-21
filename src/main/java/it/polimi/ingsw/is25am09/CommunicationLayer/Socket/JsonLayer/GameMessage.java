package it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.is25am09.Model.Player.Player;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GameMessage implements Serializable{
    private static final long serialVersionUID = 1L;
    protected String messageId;                 // ID univoco del messaggio
    protected String action;                    // Nome dell'azione
    protected String playerName;                // Giocatore che esegue l'azione
    protected Map<String, Object> parameters;   // Parametri dell'azione
    private String gameId;

    /**
     * Costruttore di default.
     */
    public GameMessage() {
        this.parameters = new HashMap<>();
    }

    public GameMessage(String action, String gameId) {
        this.action = action;
        this.gameId = gameId;
        this.parameters = new HashMap<>();
    }

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    // Getters and setters
    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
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
        return parameters != null ? parameters : new HashMap<>();
    }

    public void setParameters(Map<String, Object> parameters) {
        this.parameters = parameters != null ? parameters : new HashMap<>();
    }

    public int getIntParameter(String key) {
        if (parameters == null || !parameters.containsKey(key)) {
            throw new IllegalArgumentException("Parametro " + key + " non trovato");
        }

        Object value = parameters.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        } else if (value instanceof String) {
            try {
                return Integer.parseInt((String) value);
            } catch (NumberFormatException e) {
                throw new ClassCastException("Parametro " + key + " non è convertibile in intero");
            }
        }
        throw new ClassCastException("Parametro " + key + " non è convertibile in intero");
    }

    public boolean getBooleanParameter(String key) {
        if (parameters == null || !parameters.containsKey(key)) {
            throw new IllegalArgumentException("Parametro " + key + " non trovato");
        }

        Object value = parameters.get(key);
        if (value instanceof Boolean) {
            return (Boolean) value;
        } else if (value instanceof String) {
            return Boolean.parseBoolean((String) value);
        }
        throw new ClassCastException("Parametro " + key + " non è convertibile in booleano");
    }

    public String getStringParameter(String key) {
        if (parameters == null || !parameters.containsKey(key)) {
            throw new IllegalArgumentException("Parametro " + key + " non trovato");
        }

        Object value = parameters.get(key);
        return value != null ? value.toString() : null;
    }

    @Override
    public String toString() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.writeValueAsString(this);
        } catch (Exception e) {
            return "{"
                    + "\"messageId\": \"" + messageId + "\", "
                    + "\"action\": \"" + action + "\", "
                    + "\"playerName\": \"" + playerName + "\", "
                    + "\"parameters\": \"" + parameters + "\""
                    + "}";
        }
    }
}

