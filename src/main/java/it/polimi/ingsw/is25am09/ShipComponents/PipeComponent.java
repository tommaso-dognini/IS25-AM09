package it.polimi.ingsw.is25am09.ShipComponents;

import it.polimi.ingsw.is25am09.Boards.*;
import java.util.*;

public class PipeComponent extends ShipComponent{
    public PipeComponent(Map<Side, Integer> connectorsMap,
                         int x, int y, boolean flipped,
                         ShipBoard ownerShip){
        super(connectorsMap, x, y, flipped, ownerShip);
    }
}
