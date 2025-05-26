package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.*;

/**
 * Represents a cargo hold component for storing resources.
 * Manages resource storage with capacity limits and type restrictions.
 * Can be extended by SpecialHoldComponent for enhanced functionality.
 */
public sealed class HoldComponent extends ShipComponent permits SpecialHoldComponent {
    protected final int size;
    protected Map<ResourceType, Integer> resourceMap;

    /**
     * Constructs a new HoldComponent with specified capacity and initial resources.
     * @param connectorsMap map of connectors for each side of the component
     * @param path path to the component's image
     * @param size maximum number of resources this hold can store
     * @param resourceMap initial resource distribution (null creates empty map)
     */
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

    /**
     * Gets the maximum storage capacity of this hold.
     * @return the maximum number of resources this hold can store
     */
    @Override
    public int getSize() {
        return size;
    }

    /**
     * Gets the current resource distribution in this hold.
     * @return map of resource types and their quantities
     */
    @Override
    public Map<ResourceType, Integer> getResourceMap() {
        return resourceMap;
    }

    /**
     * Removes a specified number of resources of a given type.
     * @param resourceType the type of resource to remove
     * @param n the number of resources to remove
     * @throws Exception if trying to remove negative resources or insufficient resources available
     */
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

    /**
     * Checks if this is a special hold component.
     * @return false for regular hold, true for special hold (overridden in subclass)
     */
    @Override
    public boolean isSpecial() {
        return false;
    }

    /**
     * Calculates the total number of resources currently stored.
     * @return total count of all resources in this hold
     */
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

    /**
     * Adds resources to this hold component.
     * Regular holds cannot store red resources.
     * @param resourceType the type of resource to add
     * @param n the number of resources to add
     * @throws Exception if trying to add red resources, negative resources, or exceeding capacity
     */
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
