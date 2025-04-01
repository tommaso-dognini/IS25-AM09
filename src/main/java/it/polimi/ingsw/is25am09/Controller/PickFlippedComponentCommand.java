package it.polimi.ingsw.is25am09.Controller;

import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

public class PickFlippedComponentCommand extends Command{

    private final int gridX;
    private final int gridY;

    public  PickFlippedComponentCommand(GameInterface game, Player player, int gridX, int gridY) {
        super(game);
        this.player = player;
        this.gridX = gridX;
        this.gridY = gridY;
    }

    @Override
    public void execute() {
        game.pickComponent(player, gridX, gridY);
    }
}
