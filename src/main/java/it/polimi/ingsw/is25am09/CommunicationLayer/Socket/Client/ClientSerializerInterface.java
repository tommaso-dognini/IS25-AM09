package it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Client;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;

import java.io.IOException;

public interface ClientSerializerInterface {

    /**
     * Serializes a GameMessage object to a JSON string.
     *
     * @param message the GameMessage object to serialize
     * @return the serialized JSON string
     * @throws JsonProcessingException if an error occurs during serialization
     */
    String serializeMessage(GameMessage message) throws JsonProcessingException;

    /**
     * Deserializes a JSON string to a GameMessage object.
     *
     * @param json the JSON string to deserialize
     * @return the deserialized GameMessage object
     * @throws IOException if an error occurs during deserialization
     */
    GameMessage deserializeMessage(String json) throws IOException;
}
