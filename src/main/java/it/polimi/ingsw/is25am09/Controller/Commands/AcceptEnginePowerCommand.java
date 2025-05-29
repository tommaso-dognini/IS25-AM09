package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

/**
 * The type Accept engine power command.
 */
public class AcceptEnginePowerCommand extends Command {

    private final int x;
    private final int y;

    /**
     * Instantiates a new Accept engine power command.
     *
     * @param game   the game
     * @param player the player
     * @param id     the id
     * @param x      the x
     * @param y      the y
     */
    public AcceptEnginePowerCommand(GameInterface game, Player player, String id, int x, int y){
        super(game, player, id);
        this.x = x;
        this.y = y;
    }

    @Override
    public void execute() {
        game.acceptEnginePower(x, y, player);
    }
}
