package it.polimi.ingsw.is25am09.Controller;

import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

public abstract class Command {
    protected GameInterface game;
    protected Player player;

    public Command(GameInterface game) {
        this.game = game;
    }

    public Command(GameInterface game, Player player) {
        this.game = game;
        this.player = player;
    }

    public abstract void execute();


}
