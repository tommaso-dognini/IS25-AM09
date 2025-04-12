package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

public class RotateHandlingComponentNTimesCommand extends Command {

    private final boolean isClockwise;
    private final int nTimes;

    public RotateHandlingComponentNTimesCommand(GameInterface game, Player player, String id, int nTimes, boolean isClockwise) {
        super(game, player, id);
        this.nTimes = nTimes;
        this.isClockwise = isClockwise;
    }

    @Override
    public void execute() {
        game.rotateComponent(super.player, nTimes, isClockwise);
    }
}
