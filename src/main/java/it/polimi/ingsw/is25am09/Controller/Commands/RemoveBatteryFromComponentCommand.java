package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

/**
 * The type Remove battery from component command.
 */
public class RemoveBatteryFromComponentCommand extends Command {

    private final int x;
    private final int y;

    /**
     * Instantiates a new Remove battery from component command.
     *
     * @param game   the game
     * @param player the player
     * @param id     the id
     * @param x      the x
     * @param y      the y
     */
    public RemoveBatteryFromComponentCommand(GameInterface game, Player player, String id, int x, int y){
        super(game, player, id);
        this.x=x;
        this.y=y;
    }

    @Override
    public void execute() {
        game.removeBatteryFromComponent(x, y, player);
    }
}
