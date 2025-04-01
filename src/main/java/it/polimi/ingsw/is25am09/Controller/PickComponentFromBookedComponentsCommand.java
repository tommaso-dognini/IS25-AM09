package it.polimi.ingsw.is25am09.Controller;

import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

public class PickComponentFromBookedComponentsCommand extends  Command {

    private final int index;

    public PickComponentFromBookedComponentsCommand(GameInterface game, Player player, int index) {
        super(game);
        super.player = player;
        this.index = index;
    }

    @Override
    public void execute() {
        game.pickComponentFromBookedComponents(super.player, index);
    }
}
