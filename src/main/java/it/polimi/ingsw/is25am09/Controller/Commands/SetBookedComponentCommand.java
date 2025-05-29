package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

/**
 * The type Set booked component command.
 */
public class SetBookedComponentCommand extends Command {

    /**
     * Instantiates a new Set booked component command.
     *
     * @param game   the game
     * @param player the player
     * @param id     the id
     */
    public SetBookedComponentCommand(GameInterface game, Player player, String id){
        super(game, player, id);
    }

    @Override
    public void execute() {
        game.setBookedComponent(player);
    }
}
