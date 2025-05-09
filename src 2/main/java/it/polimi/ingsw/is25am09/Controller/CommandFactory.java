package it.polimi.ingsw.is25am09.Controller;

import com.fasterxml.jackson.databind.JsonNode;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

import java.util.HashMap;
import java.util.Map;

public class CommandFactory {

    private static Map<String, Object> decode(JsonNode data) {
        Map<String, Object> extractedData = new HashMap<>();
        data.fieldNames().forEachRemaining(fieldName -> extractedData.put(fieldName, data.get(fieldName)));
        return extractedData;
    }

    public static Command createCommand(JsonNode data,  GameInterface game) {
        Map<String, Object> extractedData = decode(data);
        switch ((String) extractedData.get("command")) {
            case "quitGame":
                return new QuitGameCommand(game, (Player)  extractedData.get("player"));

            case "addPlayer":
                break;

            case "startGame":
                break;
            case "setBookedComponent":
                break;

            case "pickComponent":
                break;

            case "pickComponentFromShipBoard":
                break;

            case "pickComponentFromBookedComponents":
                break;

            case "placeComponent":
                break;

            case "throwComponent":
                break;

            default:
                return null;
        }
        return null;
    }
}
