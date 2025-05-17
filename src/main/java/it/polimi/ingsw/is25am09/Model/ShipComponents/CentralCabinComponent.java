package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.*;

public final class CentralCabinComponent extends CabinComponent{
    private final RocketColor color;

    public CentralCabinComponent(Map<Side, Integer> connectorsMap, String path,
                                 List<InhabitantsType> inhabitants , RocketColor color) {
        super(connectorsMap, path, inhabitants);
        this.flipped=true;
        this.color = color;
    }

    //+getColor() : RocketColor

    public RocketColor getColor() {
        return color;
    }
}
