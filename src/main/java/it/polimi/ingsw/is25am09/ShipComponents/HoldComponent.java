package it.polimi.ingsw.is25am09.ShipComponents;

import java.util.*;

public class HoldComponent extends ShipComponent{
    private final int size;
    private Map<ResourceType, Integer> resourceMap;
    private boolean special;

    public HoldComponent(String name, ShipComponentType type,
                         Map<Side, Integer> connectorsMap, int x, int y, boolean flipped,
                         ShipBoard ownerShip, int size, Map<ResourceType, Integer> resourceMap,
                         boolean special) {
        super(name, type, connectorsMap, x, y, flipped, ownerShip);
        this.size = size;
        this.resourceMap = resourceMap;
        this.special = special;
    }

    //+getSize() : int

    public int getSize() {
        return size;
    }

    //+getResourceMap() : Map<ResourceType, int>

    public Map<ResourceType, Integer> getResourceMap() {
        return resourceMap;
    }

    //+removeNResources(resourceType : ResourceType, n : int) : void

    public void removeNResources(ResourceType resourceType, int n) {
        if(resourceMap.get(resourceType) >= n){
            resourceMap.put(resourceType, resourceMap.get(resourceType) - n);
        }
    }

    //+isSpecial() : bool

    public boolean isSpecial() {
        return special;
    }

    //+addResources(resourceType : ResourceType, n : int) : void

    public void addResources(ResourceType resourceType, int n) {
        if(size-n>=0){
            resourceMap.put(resourceType, resourceMap.get(resourceType) + n);
        }
    }
}
