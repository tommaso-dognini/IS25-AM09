package it.polimi.ingsw.is25am09.ShipComponents;

import it.polimi.ingsw.is25am09.Boards.*;
import java.util.*;

public class CentralCabinComponent extends CabinComponent{
    private final RocketColor color;

    public CentralCabinComponent(Map<Side, Integer> connectorsMap,
                                 int x, int y, boolean flipped,
                                 ShipBoard ownerShip, List<InhabitantsType> inhabitants , RocketColor color) {
        super(connectorsMap, x, y, flipped, ownerShip, inhabitants);
        this.color = color;
    }

    //+getColor() : RocketColor

    public RocketColor getColor() {
        return color;
    }
}
