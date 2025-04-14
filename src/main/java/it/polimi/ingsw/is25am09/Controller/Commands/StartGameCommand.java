package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

public class StartGameCommand extends Command {

    public StartGameCommand(GameInterface game, Player player, String id){
        super(game, player, id);
    }

    @Override
    public void execute() {
        if(game.getNumberOfPlayers() >= 2) {
            game.startWaitingTimer();
        }
    }
}
