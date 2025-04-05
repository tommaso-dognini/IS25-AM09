package it.polimi.ingsw.is25am09.Controller;

import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

public class AddPlayerCommand extends Command {

    public AddPlayerCommand(GameInterface game, String player, String id) {
        super(game, id);
    }

    @Override
    public void execute() {
        game.addPlayer(player.getName());
    }
}
