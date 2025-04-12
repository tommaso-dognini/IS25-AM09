package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import  it.polimi.ingsw.is25am09.Model.*;
import  it.polimi.ingsw.is25am09.Model.Player.*;

public class RotateShipBoardComponentCommand extends Command {
    private final int x;
    private final int y;
    private final boolean isClockwise;

    public RotateShipBoardComponentCommand(GameInterface game, Player player, String id, int x, int y, boolean isClockwise) {
        super(game, player, id);
        this.x = x;
        this.y = y;
        this.isClockwise = isClockwise;
    }

    @Override
    public void execute() {
        game.rotateComponent(super.player, x, y, isClockwise);
    }
}
