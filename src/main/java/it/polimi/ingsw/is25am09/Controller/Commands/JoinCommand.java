package it.polimi.ingsw.is25am09.Controller.Commands;

import it.polimi.ingsw.is25am09.Controller.Command;
import it.polimi.ingsw.is25am09.Model.GameInterface;

/**
 * The type Join command.
 */
public class JoinCommand extends Command {

    private final String playerName;

    /**
     * Instantiates a new Join command.
     *
     * @param game       the game
     * @param playerName the player name
     * @param id         the id
     */
    public JoinCommand(GameInterface game, String playerName, String id) {
        super(game, id);
        this.playerName = playerName;
    }

    @Override
    public void execute() {
        game.addPlayer(playerName);
    }
}
