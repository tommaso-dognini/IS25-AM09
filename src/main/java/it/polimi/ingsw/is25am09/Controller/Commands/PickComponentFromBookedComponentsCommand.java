package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

/**
 * The type Pick component from booked components command.
 */
public class PickComponentFromBookedComponentsCommand extends Command {

    private final int index;

    /**
     * Instantiates a new Pick component from booked components command.
     *
     * @param game   the game
     * @param player the player
     * @param id     the id
     * @param index  the index
     */
    public PickComponentFromBookedComponentsCommand(GameInterface game, Player player, String id, int index) {
        super(game, player, id);
        this.index = index;
    }

    @Override
    public void execute() {
        game.pickComponentFromBookedComponents(super.player, index);
    }
}
