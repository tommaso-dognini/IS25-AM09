package it.polimi.ingsw.is25am09.Controller;

import  it.polimi.ingsw.is25am09.Model.*;
import  it.polimi.ingsw.is25am09.Model.Player.*;

public class ThrowComponentInCoordinatesCommand extends  Command {
    private final int gridX;
    private final int gridY;

    public ThrowComponentInCoordinatesCommand(GameInterface game, Player player, int gridX, int gridY) {
        super(game);
        super.player = player;
        this.gridX = gridX;
        this.gridY = gridY;
    }

    @Override
    public void execute() {
        game.throwComponent(super.player, gridX, gridY);
    }
}
