package it.polimi.ingsw.is25am09.Model.PhysicalComponents;

import it.polimi.ingsw.is25am09.Model.Game.Game;

/**
 * The type Hour glass.
 */
public class HourGlass extends PhysicalComponent {
    private boolean expired;

    private Game game;

    /**
     * Instantiates a new Hour glass.
     *
     * @param name        the name
     * @param description the description
     * @param game        the game
     */
    public HourGlass(String name, String description, Game game) {
        super(name, description);
        this.expired = true;
        this.game = game;
    }

    /**
     * Turn upside down.
     *
     * @throws Exception the exception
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
     * Is expired boolean.
     *
     * @return the boolean
     */
    public boolean isExpired() {
        return expired;
    }

    /**
     * Sets expired.
     *
     * @param expired the expired
     */
    public void setExpired(boolean expired) {
        this.expired = expired;
    }
}