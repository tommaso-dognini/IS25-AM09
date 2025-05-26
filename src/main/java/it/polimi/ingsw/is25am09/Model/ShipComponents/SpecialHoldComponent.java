package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.*;

/**
 * Represents a special hold component that can store any type of resource, including red resources.
 * Extends HoldComponent with the ability to accept red resources that regular holds cannot store.
 * Maintains the same capacity limits as regular holds.
 */
public final class SpecialHoldComponent extends HoldComponent{

    /**
     * Constructs a new SpecialHoldComponent with specified capacity and initial resources.
     * @param connectorsMap map of connectors for each side of the component
     * @param path path to the component's image
     * @param size maximum number of resources this hold can store
     * @param resourceMap initial resource distribution
     */
    public SpecialHoldComponent(Map<Side, Integer> connectorsMap, String path,
                                int size, Map<ResourceType, Integer> resourceMap) {
        super(connectorsMap, path, size, resourceMap);
        this.flipped=false;
    }

    /**
     * Checks if this is a special hold component.
     * @return true since this is a special hold
     */
    @Override
    public boolean isSpecial() {
        return true;
    }

    /**
     * Adds resources to this special hold component.
     * Unlike regular holds, special holds can store red resources.
     * @param resourceType the type of resource to add
     * @param n the number of resources to add
     * @throws Exception if trying to add negative resources or exceeding capacity
     */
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
