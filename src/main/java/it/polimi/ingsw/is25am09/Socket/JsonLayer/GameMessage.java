package it.polimi.ingsw.is25am09.Socket.JsonLayer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.is25am09.Model.Player.Player;

import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GameMessage {
    private String messageId;                 // ID univoco del messaggio
    private String action;                    // Nome dell'azione
    private String playerName;                    // Giocatore che esegue l'azione
    private Map<String, Object> parameters;   // Parametri dell'azione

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
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.writeValueAsString(this);
        } catch (Exception e) {
            return "{"
                    + "\"messageId\": \"" + messageId + "\", "
                    + "\"action\": \"" + action + "\", "
                    + "\"playerName\": \"" + playerName + "\""
                    + "}";
        }
    }
}

