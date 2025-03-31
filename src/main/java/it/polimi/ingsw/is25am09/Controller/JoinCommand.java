package it.polimi.ingsw.is25am09.Controller;

import it.polimi.ingsw.is25am09.Model.GameInterface;

public class JoinCommand extends Command {

    private final String playerName;

    public JoinCommand(GameInterface game, String playerName) {
        super(game);
        this.playerName = playerName;
    }

    @Override
    public void execute() {
        game.addPlayer(playerName);
        if(game.getNumberOfPlayers() >= 2) {
            Controller.startWaitingTimer(game);
        }
    }
}
