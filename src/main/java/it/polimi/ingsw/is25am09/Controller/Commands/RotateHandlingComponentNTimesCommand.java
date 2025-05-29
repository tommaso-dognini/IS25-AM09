package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

/**
 * The type Rotate handling component n times command.
 */
public class RotateHandlingComponentNTimesCommand extends Command {

    private final boolean isClockwise;
    private final int nTimes;

    /**
     * Instantiates a new Rotate handling component n times command.
     *
     * @param game        the game
     * @param player      the player
     * @param id          the id
     * @param nTimes      the n times
     * @param isClockwise the is clockwise
     */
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
