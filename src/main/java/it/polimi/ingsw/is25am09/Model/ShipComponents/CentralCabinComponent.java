package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.*;

public final class CentralCabinComponent extends CabinComponent{
    private final RocketColor color;

    public CentralCabinComponent(Map<Side, Integer> connectorsMap,
                                 List<InhabitantsType> inhabitants , RocketColor color) {
        super(connectorsMap, inhabitants);
        this.flipped=true;
        this.color = color;
    }

    //+getColor() : RocketColor

    public RocketColor getColor() {
        return color;
    }
}
