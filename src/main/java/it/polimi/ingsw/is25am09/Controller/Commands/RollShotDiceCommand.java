package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;

public class RollShotDiceCommand extends Command {

    private final Dice dice;

    public RollShotDiceCommand(GameInterface game, Player player, String id, Dice dice) {
        super(game, player, id);
        this.dice = dice;
    }

    @Override
    public void execute() {
        game.rollShotDice(player, dice);
    }
}
