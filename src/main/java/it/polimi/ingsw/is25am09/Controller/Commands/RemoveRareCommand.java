package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

/**
 * The type Remove rare command.
 */
public class RemoveRareCommand extends Command {

    private final int x;
    private final int y;
    private final int quantity;

    /**
     * Instantiates a new Remove rare command.
     *
     * @param game     the game
     * @param player   the player
     * @param id       the id
     * @param x        the x
     * @param y        the y
     * @param quantity the quantity
     */
    public RemoveRareCommand(GameInterface game, Player player, String id, int x, int y, int quantity){
        super(game, player, id);
        this.x=x;
        this.y=y;
        this.quantity=quantity;
    }

    @Override
    public void execute() {
        game.removeRare(x, y, quantity, player);
    }
}
