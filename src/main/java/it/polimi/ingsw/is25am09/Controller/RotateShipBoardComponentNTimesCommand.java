package it.polimi.ingsw.is25am09.Controller;

import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

public class RotateShipBoardComponentNTimesCommand extends  Command {
    private final int x;
    private final int y;
    private final int nTimes;
    private final boolean isClockwise;

    public RotateShipBoardComponentNTimesCommand(GameInterface game, Player player, int x, int y, int nTimes, boolean isClockwise) {
        super(game);
        super.player = player;
        this.x = x;
        this.y = y;
        this.nTimes = nTimes;
        this.isClockwise = isClockwise;
    }

    @Override
    public void execute() {
        game.rotateComponent(super.player, x, y, nTimes, isClockwise);
    }
}
