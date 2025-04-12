package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import  it.polimi.ingsw.is25am09.Model.*;
import  it.polimi.ingsw.is25am09.Model.Player.*;

public class ThrowComponentInCoordinatesCommand extends Command {
    private final int x;
    private final int y;

    public ThrowComponentInCoordinatesCommand(GameInterface game, Player player, String id, int x, int y) {
        super(game, player, id);
        this.x = x;
        this.y = y;
    }

    @Override
    public void execute() {
        game.throwComponent(super.player, x, y);
    }
}
