package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;

/**
 * The type Roll shot dice command.
 */
public class RollShotDiceCommand extends Command {

    private final Dice dice;

    /**
     * Instantiates a new Roll shot dice command.
     *
     * @param game   the game
     * @param player the player
     * @param id     the id
     * @param dice   the dice
     */
    public RollShotDiceCommand(GameInterface game, Player player, String id, Dice dice) {
        super(game, player, id);
        this.dice = dice;
    }

    @Override
    public void execute() {
        game.rollShotDice(player, dice);
    }
}
