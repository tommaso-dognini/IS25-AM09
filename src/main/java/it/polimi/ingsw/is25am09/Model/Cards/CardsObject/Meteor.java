package it.polimi.ingsw.is25am09.Model.Cards.CardsObject;

import it.polimi.ingsw.is25am09.Model.ShipComponents.Side;

/**
 * Represents a Meteor object with a specific size and side.
 */
public class Meteor {
    private int size;
    private Side side;

    /**
     * Constructs a Meteor with the specified size and side.
     *
     * @param size the size of the meteor
     * @param side the side of the meteor
     */
    public Meteor(int size, Side side) {
        this.size = size;
        this.side = side;
    }

    /**
     * Returns the size of the meteor.
     *
     * @return the size of the meteor
     */
    public int getSize() {
        return size;
    }

    /**
     * Returns the side of the meteor.
     *
     * @return the side of the meteor
     */
    public Side getSide() {
        return side;
    }
}