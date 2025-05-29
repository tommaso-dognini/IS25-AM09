package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

/**
 * The type Get first card command.
 */
public class GetFirstCardCommand extends Command {
    /**
     * Instantiates a new Get first card command.
     *
     * @param game   the game
     * @param player the player
     * @param id     the id
     */
    public GetFirstCardCommand(GameInterface game, Player player, String id) {
        super(game, player, id);
    }

    @Override
    public void execute() {
        game.getFirstCard(player);
    }
}
