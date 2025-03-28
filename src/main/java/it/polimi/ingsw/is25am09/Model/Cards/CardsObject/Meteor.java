package it.polimi.ingsw.is25am09.Model.Cards.CardsObject;

import it.polimi.ingsw.is25am09.Model.ShipComponents.Side;

public class Meteor {
    public int size;
    public Side side;
    public Meteor(int size, Side side) {
        this.size = size;
        this.side = side;
    }

    public int getSize() {
        return size;
    }

    public Side getSide() {
        return side;
    }
}
