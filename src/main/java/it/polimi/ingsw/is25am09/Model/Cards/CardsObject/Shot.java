package it.polimi.ingsw.is25am09.Model.Cards.CardsObject;

import it.polimi.ingsw.is25am09.Model.ShipComponents.Side;

import java.io.Serializable;

/**
 * The type Shot.
 */
public class Shot implements Serializable {
    /**
     * The Size.
     */
    public int size;
    /**
     * The Side.
     */
    public Side side;

    /**
     * Instantiates a new Shot.
     *
     * @param size the size
     * @param side the side
     */
    public Shot(int size, Side side) {
        this.size = size;
        this.side = side;
    }

    /**
     * Gets size.
     *
     * @return the size
     */
    public int getSize() {
        return size;
    }

    /**
     * Gets side.
     *
     * @return the side
     */
    public Side getSide() {
        return side;
    }
}