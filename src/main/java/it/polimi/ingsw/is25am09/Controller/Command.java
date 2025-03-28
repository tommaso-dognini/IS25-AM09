package it.polimi.ingsw.is25am09.Controller;

import com.fasterxml.jackson.databind.JsonNode;
import it.polimi.ingsw.is25am09.Model.GameInterface;

import java.util.*;

public abstract class Command {
    protected GameInterface game;

    public Command(GameInterface game) {
        this.game = game;
    }

    public abstract void execute(JsonNode data);

    protected Map<String, Object> extractData(JsonNode data) {
        Map<String, Object> extractedData = new HashMap<>();
        data.fieldNames().forEachRemaining(fieldName -> extractedData.put(fieldName, data.get(fieldName)));
        return extractedData;
    }
}
