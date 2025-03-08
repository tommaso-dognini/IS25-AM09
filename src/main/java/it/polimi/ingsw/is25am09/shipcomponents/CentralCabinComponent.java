package it.polimi.ingsw.is25am09.shipcomponents;

import java.util.*;

public class CentralCabinComponent extends CabinComponent{
    private final RocketColor color;

    public CentralCabinComponent(String name, ShipComponentType type,
                          Map<Side, Integer> connectorsMap, int x, int y, boolean flipped,
                          ShipBoard ownerShip, List<InhabitantsType> inhabitants , RocketColor color) {
        super(name, type, connectorsMap, x, y, flipped, ownerShip, inhabitants);
        this.color = color;
    }

    //+getColor() : RocketColor

    public RocketColor getColor() {
        return color;
    }
}
