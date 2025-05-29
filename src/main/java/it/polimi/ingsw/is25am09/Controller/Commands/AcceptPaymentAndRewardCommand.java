package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

/**
 * The type Accept payment and reward command.
 */
public class AcceptPaymentAndRewardCommand extends Command {
    /**
     * Instantiates a new Accept payment and reward command.
     *
     * @param game   the game
     * @param player the player
     * @param id     the id
     */
    public AcceptPaymentAndRewardCommand(GameInterface game, Player player, String id) {
        super(game, player, id);
    }

    @Override
    public void execute() {
        game.acceptPaymentAndReward(player);
    }
}
