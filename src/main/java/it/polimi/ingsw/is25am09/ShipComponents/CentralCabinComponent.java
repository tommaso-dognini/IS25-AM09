package it.polimi.ingsw.is25am09.ShipComponents;

import java.util.*;

public final class CentralCabinComponent extends CabinComponent{
    private final RocketColor color;

    public CentralCabinComponent(Map<Side, Integer> connectorsMap,
                                 boolean flipped, List<InhabitantsType> inhabitants , RocketColor color) {
        super(connectorsMap, flipped, inhabitants);
        this.color = color;
    }

    //+getColor() : RocketColor

    public RocketColor getColor() {
        return color;
    }
}
