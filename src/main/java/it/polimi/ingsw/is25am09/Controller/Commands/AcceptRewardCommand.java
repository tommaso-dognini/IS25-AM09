package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

/**
 * The type Accept reward command.
 */
public class AcceptRewardCommand extends Command {
    /**
     * Instantiates a new Accept reward command.
     *
     * @param game   the game
     * @param player the player
     * @param id     the id
     */
    public AcceptRewardCommand(GameInterface game, Player player, String id) {
        super(game, player, id);
    }

    @Override
    public void execute() {
        game.acceptReward(player);
    }
}
