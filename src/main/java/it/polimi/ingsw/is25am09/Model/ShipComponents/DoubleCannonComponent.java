package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.*;

public final class DoubleCannonComponent extends CannonComponent{

    public DoubleCannonComponent(Map<Side, Integer> connectorsMap, String path) {
        super(connectorsMap, path);
        this.flipped=false;
        this.pointing = Side.NORTH;
    }

    //+isDouble(): bool
    @Override
    public boolean isDouble(){
        return true;
    }
}
