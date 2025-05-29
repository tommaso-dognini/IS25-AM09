package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

/**
 * The type Choose best ship command.
 */
public class ChooseBestShipCommand extends Command {

    private final Player playerWithBestShip;

    /**
     * Instantiates a new Choose best ship command.
     *
     * @param game               the game
     * @param player             the player
     * @param id                 the id
     * @param playerWithBestShip the player with best ship
     */
    public ChooseBestShipCommand(GameInterface game, Player player, String id, Player playerWithBestShip) {
        super(game, player, id);
        this.playerWithBestShip = playerWithBestShip;
    }

    @Override
    public void execute() {
        game.chooseBestShip(player, playerWithBestShip);
    }
}
