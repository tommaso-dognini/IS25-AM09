package it.polimi.ingsw.is25am09.ShipComponents;

import it.polimi.ingsw.is25am09.Boards.*;
import java.util.*;


public class HoldComponent extends ShipComponent{
    private final int size;
    private Map<ResourceType, Integer> resourceMap;
    private final boolean special;

    public HoldComponent(Map<Side, Integer> connectorsMap,
                         int x, int y, boolean flipped,
                         ShipBoard ownerShip, int size, Map<ResourceType, Integer> resourceMap,
                         boolean special) {
        super(connectorsMap, x, y, flipped, ownerShip);
        this.size = size;
        this.resourceMap = resourceMap;
        this.special = special;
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
        return special;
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
