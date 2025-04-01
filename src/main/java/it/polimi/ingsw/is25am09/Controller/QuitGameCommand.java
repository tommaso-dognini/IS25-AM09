package it.polimi.ingsw.is25am09.Controller;

import it.polimi.ingsw.is25am09.Model.*;
import it.polimi.ingsw.is25am09.Model.Player.Player;

public class QuitGameCommand extends Command {

    public QuitGameCommand(GameInterface game, Player player) {
        super(game);
        super.player = player;
    }

    @Override
    public void execute() {
        game.quitGame(super.player);
    }
}
