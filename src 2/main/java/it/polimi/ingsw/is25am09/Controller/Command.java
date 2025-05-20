package it.polimi.ingsw.is25am09.Controller;

import com.fasterxml.jackson.databind.JsonNode;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

import java.util.*;

public abstract class Command {
    protected GameInterface game;
    protected Player player;

    public Command(GameInterface game) {
        this.game = game;
    }

    public abstract void execute();
}
