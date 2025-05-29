package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

/**
 * The type Finish placing inhabitants command.
 */
public class FinishPlacingInhabitantsCommand extends Command {

    /**
     * Instantiates a new Finish placing inhabitants command.
     *
     * @param game   the game
     * @param player the player
     * @param id     the id
     */
    public FinishPlacingInhabitantsCommand(GameInterface game, Player player, String id) {
        super(game, player, id);
    }

    @Override
    public void execute() {
        game.finishPlacingInhabitants(player);
    }
}
