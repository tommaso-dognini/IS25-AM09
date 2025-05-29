package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;

/**
 * The type Roll meteor dice command.
 */
public class RollMeteorDiceCommand extends Command {

    private final Dice dice;

    /**
     * Instantiates a new Roll meteor dice command.
     *
     * @param game   the game
     * @param player the player
     * @param id     the id
     * @param dice   the dice
     */
    public RollMeteorDiceCommand(GameInterface game, Player player, String id, Dice dice) {
        super(game, player, id);
        this.dice = dice;
    }

    @Override
    public void execute() {
        game.rollMeteorDice(player, dice);
    }
}
