package it.polimi.ingsw.is25am09.shipcomponents;

import java.util.*;

public class PipeComponent extends ShipComponent{
    public PipeComponent(Map<Side, Integer> connectorsMap,
                         int x, int y, boolean flipped,
                         ShipBoard ownerShip){
        super(connectorsMap, x, y, flipped, ownerShip);
    }
}
