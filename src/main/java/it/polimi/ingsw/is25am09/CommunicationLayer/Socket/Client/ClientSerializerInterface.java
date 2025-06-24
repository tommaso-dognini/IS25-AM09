package it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Client;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;

import java.io.IOException;
import java.io.Serializable;

/**
 * The interface Client serializer interface.
 */
public interface ClientSerializerInterface extends Serializable {

    /**
     * Serialize message string.
     *
     * @param message the message
     * @return the string
     * @throws JsonProcessingException the json processing exception
     */
    String serializeMessage(GameMessage message) throws JsonProcessingException;

    /**
     * Deserialize message game message.
     *
     * @param json the json
     * @return the game message
     * @throws IOException the io exception
     */
    GameMessage deserializeMessage(String json) throws IOException;
}
