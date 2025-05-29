package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

/**
 * The type Throw component command.
 */
public class ThrowComponentCommand extends Command {

    /**
     * Instantiates a new Throw component command.
     *
     * @param game   the game
     * @param player the player
     * @param id     the id
     */
    public ThrowComponentCommand(GameInterface game, Player player, String id) {
        super(game, player, id);
    }

    @Override
    public void execute() {
        game.throwComponent(super.player);
    }
}
