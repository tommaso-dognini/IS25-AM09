package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.*;

public final class SpecialHoldComponent extends HoldComponent{

    public SpecialHoldComponent(Map<Side, Integer> connectorsMap, String path,
                                int size, Map<ResourceType, Integer> resourceMap) {
        super(connectorsMap, path, size, resourceMap);
        this.flipped=false;
    }

    //+isSpecial() : bool
    @Override
    public boolean isSpecial() {
        return true;
    }

    //+addResources(resourceType : ResourceType, n : int) : void
    @Override
    public void addResources(ResourceType resourceType, int n) throws Exception {
        if (n < 0){
            throw new Exception("You can't add negative resources");
        }

        if (getNumTotalResources() + n > size){
            throw new Exception("Max capacity exceeded");
        }
        if (resourceMap==null ||!resourceMap.containsKey(resourceType))
        {
            resourceMap.put(resourceType, n);
        }
        else {
            resourceMap.put(resourceType, resourceMap.get(resourceType) + n);
        }
    }
}
