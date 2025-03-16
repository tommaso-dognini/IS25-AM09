package it.polimi.ingsw.is25am09.ShipComponents;

import java.util.*;

public final class SpecialHoldComponent extends HoldComponent{

    public SpecialHoldComponent(Map<Side, Integer> connectorsMap, boolean flipped, int size, Map<ResourceType, Integer> resourceMap) {
        super(connectorsMap, flipped, size, resourceMap);
    }

    //+isSpecial() : bool
    @Override
    public boolean isSpecial() {
        return true;
    }
}
