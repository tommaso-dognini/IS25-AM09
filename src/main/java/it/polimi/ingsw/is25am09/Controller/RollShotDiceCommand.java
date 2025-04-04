package it.polimi.ingsw.is25am09.Controller;

import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;

public class RollShotDiceCommand extends Command {

    private final Dice dice;

    public RollShotDiceCommand(GameInterface game, Player player, Dice dice) {
        super(game, player);
        this.dice = dice;
    }

    @Override
    public void execute() {
        game.rollShotDice(player, dice);
    }
}
