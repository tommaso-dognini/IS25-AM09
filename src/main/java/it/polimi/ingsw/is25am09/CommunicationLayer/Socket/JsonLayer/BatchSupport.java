package it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;

public class BatchSupport {
    private ObjectMapper objectMapper = new ObjectMapper();

    public String serializeBatch(List<GameMessage> messages) throws JsonProcessingException {
        return objectMapper.writeValueAsString(messages);
    }

    public List<GameMessage> deserializeBatch(String json) throws IOException {
        return objectMapper.readValue(json, new TypeReference<List<GameMessage>>(){});
    }

    public boolean isBatchMessage(String json) {
        try {
            // Verifica se il json inizia con '[' che indica un array
            return json.trim().startsWith("[");
        } catch (Exception e) {
            return false;
        }
    }
}