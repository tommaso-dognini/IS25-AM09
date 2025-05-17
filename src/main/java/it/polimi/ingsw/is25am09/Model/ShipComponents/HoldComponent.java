package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.*;

public sealed class HoldComponent extends ShipComponent permits SpecialHoldComponent {
    protected final int size;
    protected Map<ResourceType, Integer> resourceMap;

    public HoldComponent(Map<Side, Integer> connectorsMap, String path,
                         int size, Map<ResourceType, Integer> resourceMap) {
        super(connectorsMap, path);
        this.flipped=false;
        this.size = size;
        if(resourceMap==null){
            this.resourceMap = new HashMap<>();
        }else{
            this.resourceMap = resourceMap;
        }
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
        if (n < 0){
            throw new Exception("You can't remove negative resources");
        }
        if(resourceMap.containsKey(resourceType) && (resourceMap.get(resourceType) >= n)){
            resourceMap.put(resourceType, resourceMap.get(resourceType) - n);
        }
        else {
            throw new Exception("Risorse nulle o insufficienti");
        }
    }

    //+isSpecial() : bool
    @Override
    public boolean isSpecial() {
        return false;
    }

    @Override
    protected int getNumTotalResources() {
        int total = 0;
        if(resourceMap == null || resourceMap.isEmpty()){
            return 0;
        }
        for (ResourceType resourceType : resourceMap.keySet()) {
            total += resourceMap.get(resourceType);
        }
        return total;
    }

    //+addResources(resourceType : ResourceType, n : int) : void
    @Override
    public void addResources(ResourceType resourceType, int n) throws Exception {
        if (resourceType == ResourceType.RED) {
            throw new Exception("You can't add red resources here");
        }
        if (n < 0){
            throw new Exception("You can't add negative resources");
        }

        if (getNumTotalResources() + n > size){
            throw new Exception("Max capacity exceeded");
        }
        if (resourceMap==null || !resourceMap.containsKey(resourceType))
        {
            resourceMap.put(resourceType, n);
        }
        else {
            resourceMap.put(resourceType, resourceMap.get(resourceType) + n);
        }
    }
}
