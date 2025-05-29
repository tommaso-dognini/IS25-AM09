package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

/**
 * The type Finish assembling command.
 */
public class FinishAssemblingCommand extends Command {

    private final int position;
    private GameController controller;

    /**
     * Instantiates a new Finish assembling command.
     *
     * @param game       the game
     * @param player     the player
     * @param id         the id
     * @param position   the position
     * @param controller the controller
     */
    public FinishAssemblingCommand(GameInterface game, Player player, String id, int position, GameController controller) {
        super(game, player, id);
        this.position = position;
        this.controller = controller;
    }

    @Override
    public void execute() {
        game.finishAssembling(player, position);
    }
}
