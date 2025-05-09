package it.polimi.ingsw.is25am09.Controller;

import com.fasterxml.jackson.databind.JsonNode;
import it.polimi.ingsw.is25am09.Model.*;
import it.polimi.ingsw.is25am09.Model.Player.*;

import java.util.*;

public class QuitGameCommand extends Command {

    public QuitGameCommand(GameInterface game, Player player) {
        super(game);
        super.player = player;
    }

    @Override
    public void execute() {
        super.game.quitGame(super.player);
    }
}
