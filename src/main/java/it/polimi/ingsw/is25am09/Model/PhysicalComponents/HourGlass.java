package it.polimi.ingsw.is25am09.Model.PhysicalComponents;

import it.polimi.ingsw.is25am09.Controller.*;
import it.polimi.ingsw.is25am09.Model.Game.Game;

/**
 * Represents an hourglass component in the game.
 * This class extends PhysicalComponent and provides functionality for timing game events.
 */
public class HourGlass extends PhysicalComponent {
    /** Indicates whether the hourglass has expired (sand has run out) */
    private boolean expired;

    /** Reference to the game instance that uses this hourglass */
    private Game game;

    /**
     * Constructs a new HourGlass with a specified name, description, and game reference.
     *
     * @param name the name of the hourglass
     * @param description the description of the hourglass
     * @param game the game instance that will use this hourglass
     */
    public HourGlass(String name, String description, Game game) {
        super(name, description);
        this.expired = true;
        this.game = game;
    }

    /**
     * Turns the hourglass upside down to start the timer.
     * If the hourglass is already running, throws an exception.
     *
     * @throws Exception if the hourglass is already running
     */
    public void turnUpsideDown() throws Exception{
        if (expired) {
            expired = false;
            game.startHourGlassTimer(this);
        }
        else{
            throw new Exception("Hourglass is running, can't turn it upside down");
        }
    }

    /**
     * Checks if the hourglass has expired.
     *
     * @return true if the hourglass has expired, false otherwise
     */
    public boolean isExpired() {
        return expired;
    }

    /**
     * Sets the expired state of the hourglass.
     *
     * @param expired the new expired state
     */
    public void setExpired(boolean expired) {
        this.expired = expired;
    }
}