package it.polimi.ingsw.is25am09.Controller;

import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

public class RotateHandlingComponentNTimesCommand extends  Command {

    private final boolean isClockwise;
    private final int nTimes;

    public RotateHandlingComponentNTimesCommand(GameInterface game, Player player, int nTimes, boolean isClockwise) {
        super(game);
        super.player = player;
        this.nTimes = nTimes;
        this.isClockwise = isClockwise;
    }

    @Override
    public void execute() {
        game.rotateComponent(super.player, nTimes, isClockwise);
    }
}
