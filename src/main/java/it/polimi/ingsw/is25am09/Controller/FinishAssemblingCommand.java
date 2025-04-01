package it.polimi.ingsw.is25am09.Controller;

import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

public class FinishAssemblingCommand extends  Command {

    private final int position;
    private Controller controller;

    public FinishAssemblingCommand(GameInterface game, Player player, int position, Controller controller) {
        super(game);
        this.player = player;
        this.position = position;
        this.controller = controller;
    }

    @Override
    public void execute() {
        game.finishAssembling(player, position);
        controller.finishAssembling(player);
    }
}
