package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.HashMap;
import java.util.Map;

/**
 * The type Hold component.
 */
public sealed class HoldComponent extends ShipComponent permits SpecialHoldComponent {
    /**
     * The Size.
     */
    protected final int size;
    /**
     * The Resource map.
     */
    protected Map<ResourceType, Integer> resourceMap;

    /**
     * Instantiates a new Hold component.
     *
     * @param connectorsMap the connectors map
     * @param path          the path
     * @param dumbComponent if it is a dumb component
     * @param size          the size
     * @param resourceMap   the resource map
     */
    public HoldComponent(Map<Side, Integer> connectorsMap, String path, boolean dumbComponent,
                         int size, Map<ResourceType, Integer> resourceMap) {
        super(connectorsMap, path, dumbComponent);
        this.flipped = false;
        this.size = size;
        if (resourceMap == null) {
            this.resourceMap = new HashMap<>();
        } else {
            this.resourceMap = resourceMap;
        }
    }

    @Override
    public int getSize() {
        return size;
    }

    @Override
    public Map<ResourceType, Integer> getResourceMap() {
        return resourceMap;
    }

    @Override
    public void removeNResources(ResourceType resourceType, int n) throws Exception {
        if (n < 0){
            throw new Exception("You can't remove negative resources");
        }
        if(resourceMap.containsKey(resourceType) && (resourceMap.get(resourceType) >= n)){
            resourceMap.put(resourceType, resourceMap.get(resourceType) - n);
        }
        else {
            throw new Exception("Null or insufficient resources");
        }
    }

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
