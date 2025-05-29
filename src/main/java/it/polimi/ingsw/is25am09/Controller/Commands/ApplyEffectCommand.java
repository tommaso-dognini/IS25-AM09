package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

/**
 * The type Apply effect command.
 */
public class ApplyEffectCommand extends Command {
    /**
     * Instantiates a new Apply effect command.
     *
     * @param game   the game
     * @param player the player
     * @param id     the id
     */
    public ApplyEffectCommand(GameInterface game, Player player, String id) {
        super(game, player, id);
    }

    @Override
    public void execute() {
        game.applyEffect(player);
    }
}
