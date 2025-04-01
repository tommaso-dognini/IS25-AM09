package it.polimi.ingsw.is25am09.Controller;

import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

public class RotateHandlingComponentCommand extends  Command {

    private final boolean isClockwise;

    public RotateHandlingComponentCommand(GameInterface game, Player player, boolean isClockwise) {
        super(game);
        super.player = player;
        this.isClockwise = isClockwise;
    }

    @Override
    public void execute() {
        game.rotateComponent(super.player, isClockwise);
    }
}
