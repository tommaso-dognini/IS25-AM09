package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

/**
 * The type Move hour glass command.
 */
public class MoveHourGlassCommand extends Command {

    /**
     * Instantiates a new Move hour glass command.
     *
     * @param game   the game
     * @param player the player
     * @param id     the id
     */
    public MoveHourGlassCommand(GameInterface game, Player player, String id) {
        super(game, player, id);
    }

    @Override
    public void execute() {
        game.moveHourglass(player);
    }
}
