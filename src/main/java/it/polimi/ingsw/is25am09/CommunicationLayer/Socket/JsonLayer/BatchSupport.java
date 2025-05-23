package it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;

/**
 * Utility class for handling batch operations with GameMessage objects.
 * Provides serialization and deserialization of message batches for efficient communication.
 */
public class BatchSupport {
    private ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Serializes a list of GameMessages into a JSON string.
     * @param messages the list of messages to serialize
     * @return JSON string representation of the message batch
     * @throws JsonProcessingException if serialization fails
     */
    public String serializeBatch(List<GameMessage> messages) throws JsonProcessingException {
        return objectMapper.writeValueAsString(messages);
    }

    /**
     * Deserializes a JSON string into a list of GameMessages.
     * @param json the JSON string to deserialize
     * @return list of GameMessage objects
     * @throws IOException if deserialization fails
     */
    public List<GameMessage> deserializeBatch(String json) throws IOException {
        return objectMapper.readValue(json, new TypeReference<List<GameMessage>>(){});
    }

    /**
     * Checks if a JSON string represents a batch message (array format).
     * @param json the JSON string to check
     * @return true if the JSON represents a batch (starts with '['), false otherwise
     */
    public boolean isBatchMessage(String json) {
        try {
            // Check if the JSON starts with '[' which indicates an array
            return json.trim().startsWith("[");
        } catch (Exception e) {
            return false;
        }
    }
}
