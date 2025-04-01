package it.polimi.ingsw.is25am09.Controller;

import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

public class ThrowComponentCommand extends Command {

    public ThrowComponentCommand(GameInterface game, Player player) {
        super(game);
        super.player = player;
    }

    @Override
    public void execute() {
        game.throwComponent(super.player);
    }
}
