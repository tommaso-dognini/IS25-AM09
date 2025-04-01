package it.polimi.ingsw.is25am09.Controller;

import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

public class StartGameCommand extends Command{

    public StartGameCommand(GameInterface game, Player player){
        super(game);
        this.player=player;
    }

    @Override
    public void execute() {
        if(game.getNumberOfPlayers() >= 2) {
            Controller.startWaitingTimer(game);
        }
    }
}
