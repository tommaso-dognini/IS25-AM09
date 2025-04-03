package it.polimi.ingsw.is25am09.ShipComponents;

import java.util.*;

public final class SpecialHoldComponent extends HoldComponent{

    public SpecialHoldComponent(Map<Side, Integer> connectorsMap,
                                int size, Map<ResourceType, Integer> resourceMap) {
        super(connectorsMap, size, resourceMap);
        this.flipped=false;
    }

    //+isSpecial() : bool
    @Override
    public boolean isSpecial() {
        return true;
    }
}
