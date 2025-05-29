package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

/**
 * The type Activate shield command.
 */
public class ActivateShieldCommand extends Command {

    private final int x;
    private final int y;

    /**
     * Instantiates a new Activate shield command.
     *
     * @param game   the game
     * @param player the player
     * @param id     the id
     * @param x      the x
     * @param y      the y
     */
    public ActivateShieldCommand(GameInterface game, Player player, String id, int x, int y) {
        super(game, player, id);
        this.x = x;
        this.y = y;
    }

    @Override
    public void execute() {
        game.activateShield(player, x, y);
    }
}
