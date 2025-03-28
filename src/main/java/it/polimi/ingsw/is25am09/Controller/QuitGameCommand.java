package it.polimi.ingsw.is25am09.Controller;

import com.fasterxml.jackson.databind.JsonNode;
import it.polimi.ingsw.is25am09.Model.*;
import it.polimi.ingsw.is25am09.Model.Player.*;

import java.util.*;

public class QuitGameCommand extends Command {
    public QuitGameCommand(GameInterface game) {
        super(game);
    }

    @Override
    public void execute(JsonNode data) {
        //TODO: player extraction from data
        Map<String, Object> map = extractData(data);
        game.quitGame((Player)map.get("player"));
    }
}
