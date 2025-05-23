package it.polimi.ingsw.is25am09.Controller;

import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

/**
 * Abstract base class for all game commands using the Command pattern.
 * Each command encapsulates a specific game action that can be executed.
 */
public abstract class Command {
    protected GameInterface game;
    protected Player player;
    protected String id;

    /**
     * Constructs a command with game reference and identifier.
     * @param game the game interface to operate on
     * @param id unique identifier for this command
     */
    public Command(GameInterface game, String id) {
        this.game = game;
        this.id = id;
    }

    /**
     * Constructs a command with game reference, player, and identifier.
     * @param game the game interface to operate on
     * @param player the player executing the command
     * @param id unique identifier for this command
     */
    public Command(GameInterface game, Player player, String id) {
        this.game = game;
        this.player = player;
        this.id = id;
    }

    /**
     * Executes the command logic.
     * This method must be implemented by all concrete command classes.
     */
    public abstract void execute();
}
