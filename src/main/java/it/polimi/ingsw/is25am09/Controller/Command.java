package it.polimi.ingsw.is25am09.Controller;

import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;

import java.io.Serializable;

/**
 * The type Command.
 */
public abstract class Command implements Serializable {
    /**
     * The Game.
     */
    protected GameInterface game;
    /**
     * The Player.
     */
    protected Player player;
    /**
     * The Id.
     */
    protected String id;

    /**
     * Instantiates a new Command.
     *
     * @param game the game
     * @param id   the id
     */
    public Command(GameInterface game, String id) {
        this.game = game;
        this.id = id;
    }

    /**
     * Instantiates a new Command.
     *
     * @param game   the game
     * @param player the player
     * @param id     the id
     */
    public Command(GameInterface game, Player player, String id) {
        this.game = game;
        this.player = player;
        this.id = id;
    }

    /**
     * Execute.
     */
    public abstract void execute();
}
