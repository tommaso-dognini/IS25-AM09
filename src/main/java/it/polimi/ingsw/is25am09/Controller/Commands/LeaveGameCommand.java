package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;


/**
 * The type Leave game command.
 */
public class LeaveGameCommand extends Command {
    /**
     * Instantiates a new Leave game command.
     *
     * @param game   the game
     * @param player the player
     * @param id     the id
     */
    public LeaveGameCommand(GameInterface game, Player player, String id) {
        super(game, player, id);
    }

    @Override
    public void execute() {
        game.leaveGame(player);
    }
}
