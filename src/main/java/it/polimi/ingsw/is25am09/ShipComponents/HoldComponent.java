package it.polimi.ingsw.is25am09.ShipComponents;

import java.util.*;

public sealed class HoldComponent extends ShipComponent permits SpecialHoldComponent {
    private final int size;
    private Map<ResourceType, Integer> resourceMap;

    public HoldComponent(Map<Side, Integer> connectorsMap,
                         boolean flipped,
                         int size, Map<ResourceType, Integer> resourceMap) {
        super(connectorsMap, flipped);
        this.size = size;
        this.resourceMap = resourceMap;
    }

    //+getSize() : int
    @Override
    public int getSize() {
        return size;
    }

    //+getResourceMap() : Map<ResourceType, int>
    @Override
    public Map<ResourceType, Integer> getResourceMap() {
        return resourceMap;
    }

    //+removeNResources(resourceType : ResourceType, n : int) : void
    @Override
    public void removeNResources(ResourceType resourceType, int n) throws Exception {
        if(resourceMap.get(resourceType) >= n || n <= 0){
            resourceMap.put(resourceType, resourceMap.get(resourceType) - n);
        }
        else {
            throw new Exception("Risorse nulle o insufficienti per " + resourceType);
        }
    }

    //+isSpecial() : bool
    @Override
    public boolean isSpecial() {
        return false;
    }

    //+addResources(resourceType : ResourceType, n : int) : void
    @Override
    public void addResources(ResourceType resourceType, int n) throws Exception {
        if(resourceMap.get(resourceType) + n <= size || n <= 0){
            resourceMap.put(resourceType, resourceMap.get(resourceType) + n);
        } else {
            throw new Exception("Risorse nulle o Capacità massima superata per " + resourceType);
        }
    }
}
