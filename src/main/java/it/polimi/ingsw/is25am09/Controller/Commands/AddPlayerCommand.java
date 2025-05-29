package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;

/**
 * The type Add player command.
 */
public class AddPlayerCommand extends Command {

    /**
     * Instantiates a new Add player command.
     *
     * @param game   the game
     * @param player the player
     * @param id     the id
     */
    public AddPlayerCommand(GameInterface game, String player, String id) {
        super(game, id);
    }

    @Override
    public void execute() {
        game.addPlayer(player.getName());
    }
}
