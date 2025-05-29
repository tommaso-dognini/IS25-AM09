package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

/**
 * The type Rotate ship board component n times command.
 */
public class RotateShipBoardComponentNTimesCommand extends Command {
    private final int x;
    private final int y;
    private final int nTimes;
    private final boolean isClockwise;

    /**
     * Instantiates a new Rotate ship board component n times command.
     *
     * @param game        the game
     * @param player      the player
     * @param id          the id
     * @param x           the x
     * @param y           the y
     * @param nTimes      the n times
     * @param isClockwise the is clockwise
     */
    public RotateShipBoardComponentNTimesCommand(GameInterface game, Player player, String id, int x, int y, int nTimes, boolean isClockwise) {
        super(game, player, id);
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
