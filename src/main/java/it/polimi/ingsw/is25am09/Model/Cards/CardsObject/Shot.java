package it.polimi.ingsw.is25am09.Model.Cards.CardsObject;

import it.polimi.ingsw.is25am09.Model.ShipComponents.Side;

/**
 * Represents a Shot card with a specific size and side.
 */
public class Shot {
    public int size;
    public Side side;

    /**
     * Constructs a Shot with the specified size and side.
     *
     * @param size the size of the shot
     * @param side the side of the shot
     */
    public Shot(int size, Side side) {
        this.size = size;
        this.side = side;
    }

    /**
     * Returns the size of the shot.
     *
     * @return the size of the shot
     */
    public int getSize() {
        return size;
    }

    /**
     * Returns the side of the shot.
     *
     * @return the side of the shot
     */
    public Side getSide() {
        return side;
    }
}