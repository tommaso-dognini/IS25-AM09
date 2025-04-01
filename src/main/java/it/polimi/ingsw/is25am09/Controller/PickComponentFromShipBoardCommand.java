package it.polimi.ingsw.is25am09.Controller;

import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

public class PickComponentFromShipBoardCommand extends Command {
    private final int x;
    private final int y;

    public PickComponentFromShipBoardCommand(GameInterface game, Player player, int x, int y) {
        super(game);
        this.player = player;
        this.x = x;
        this.y = y;
    }

    @Override
    public void execute() {
        game.pickComponentFromShipBoard(player, x, y);
    }
}
