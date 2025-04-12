package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

public class DeclineShieldCommand extends Command {

    public DeclineShieldCommand(GameInterface game, Player player, String id){
        super(game, player, id);
    }

    @Override
    public void execute() {
        game.declineShield(player);
    }
}
