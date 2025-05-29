package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

/**
 * The type Rotate handling component command.
 */
public class RotateHandlingComponentCommand extends Command {

    private final boolean isClockwise;

    /**
     * Instantiates a new Rotate handling component command.
     *
     * @param game        the game
     * @param player      the player
     * @param id          the id
     * @param isClockwise the is clockwise
     */
    public RotateHandlingComponentCommand(GameInterface game, Player player, String id, boolean isClockwise) {
        super(game, player, id);
        this.isClockwise = isClockwise;
    }

    @Override
    public void execute() {
        game.rotateComponent(super.player, isClockwise);
    }
}
