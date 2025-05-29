package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

/**
 * The type Choose planet command.
 */
public class ChoosePlanetCommand extends Command {

    private final int planetIndex;

    /**
     * Instantiates a new Choose planet command.
     *
     * @param game        the game
     * @param player      the player
     * @param id          the id
     * @param planetIndex the planet index
     */
    public ChoosePlanetCommand(GameInterface game, Player player, String id, int planetIndex) {
        super(game, player, id);
        this.planetIndex = planetIndex;
    }

    @Override
    public void execute() {
        game.choosePlanet(player, planetIndex);
    }
}
