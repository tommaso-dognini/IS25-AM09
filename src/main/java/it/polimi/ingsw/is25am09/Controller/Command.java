package it.polimi.ingsw.is25am09.Controller;

import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Socket.JsonLayer.GameUpdateMessage;

public abstract class Command {
    protected GameInterface game;
    protected Player player;
    protected String id;

    public Command(GameInterface game, String id) {
        this.game = game;
        this.id = id;
    }

    public Command(GameInterface game, Player player, String id) {
        this.game = game;
        this.player = player;
        this.id = id;
    }

    public abstract void execute();
}
