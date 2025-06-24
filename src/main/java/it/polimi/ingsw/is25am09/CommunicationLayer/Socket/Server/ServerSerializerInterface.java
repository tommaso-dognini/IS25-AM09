package it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Server;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;

import java.io.IOException;
import java.io.Serializable;

/**
 * The interface Server serializer interface.
 */
public interface ServerSerializerInterface extends Serializable {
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
