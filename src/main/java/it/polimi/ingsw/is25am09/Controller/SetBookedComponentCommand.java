package it.polimi.ingsw.is25am09.Controller;

import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

public class SetBookedComponentCommand extends Command{

    public SetBookedComponentCommand(GameInterface game, Player player){
        super(game);
        this.player=player;
    }

    @Override
    public void execute() {
        game.setBookedComponent(player);
    }
}
