package it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * The type Game message.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GameMessage implements Serializable{
    private static final long serialVersionUID = 1L;
    /**
     * The Message id.
     */
    protected String messageId;                 // ID univoco del messaggio
    /**
     * The Action.
     */
    protected String action;                    // Nome dell'azione
    /**
     * The Player name.
     */
    protected String playerName;                // Giocatore che esegue l'azione
    /**
     * The Parameters.
     */
    protected Map<String, Object> parameters;   // Parametri dell'azione
    private String gameId;
    private String clientId = null;                   // ID del client che invia il messaggio

    /**
     * Instantiates a new Game message.
     */
    public GameMessage() {
        this.parameters = new HashMap<>();
    }

    /**
     * Instantiates a new Game message.
     *
     * @param action the action
     * @param gameId the game id
     */
    public GameMessage(String action, String gameId) {
        this.action = action;
        this.gameId = gameId;
        this.parameters = new HashMap<>();
    }

    /**
     * Instantiates a new Game message.
     *
     * @param action   the action
     * @param gameId   the game id
     * @param clientId the client id
     */
    public GameMessage(String action, String gameId, String clientId) {
        this.action = action;
        this.gameId = gameId;
        this.clientId = clientId;
        this.parameters = new HashMap<>();
    }

    /**
     * Gets game id.
     *
     * @return the game id
     */
    public String getGameId() {
        return gameId;
    }

    /**
     * Gets game level.
     *
     * @return the game level
     */
    public int getGameLevel() {
        return parameters.containsKey("gameLevel") ? (int) parameters.get("gameLevel") : 0;
    }

    /**
     * Sets game id.
     *
     * @param gameId the game id
     */
    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    /**
     * Gets message id.
     *
     * @return the message id
     */
// Getters and setters
    public String getMessageId() {
        return messageId;
    }

    /**
     * Sets message id.
     *
     * @param messageId the message id
     */
    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    /**
     * Gets action.
     *
     * @return the action
     */
    public String getAction() {
        return action;
    }

    /**
     * Sets action.
     *
     * @param action the action
     */
    public void setAction(String action) {
        this.action = action;
    }

    /**
     * Gets player name.
     *
     * @return the player name
     */
    public String getPlayerName() {
        return playerName;
    }

    /**
     * Sets player name.
     *
     * @param playerName the player name
     */
    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    /**
     * Gets parameters.
     *
     * @return the parameters
     */
    public Map<String, Object> getParameters() {
        return parameters != null ? parameters : new HashMap<>();
    }

    /**
     * Sets parameters.
     *
     * @param parameters the parameters
     */
    public void setParameters(Map<String, Object> parameters) {
        this.parameters = parameters != null ? parameters : new HashMap<>();
    }

    /**
     * Gets int parameter.
     *
     * @param key the key
     * @return the int parameter
     */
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

    /**
     * Gets boolean parameter.
     *
     * @param key the key
     * @return the boolean parameter
     */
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

    /**
     * Gets string parameter.
     *
     * @param key the key
     * @return the string parameter
     */
    public String getStringParameter(String key) {
        if (parameters == null || !parameters.containsKey(key)) {
            throw new IllegalArgumentException("Parametro " + key + " non trovato");
        }

        Object value = parameters.get(key);
        return value != null ? value.toString() : null;
    }

    /**
     * Gets client id.
     *
     * @return the client id
     */
    public String getClientId() {
        return clientId;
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

