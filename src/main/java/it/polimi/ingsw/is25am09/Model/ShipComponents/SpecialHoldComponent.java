package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.Map;

/**
 * The type Special hold component.
 */
public final class SpecialHoldComponent extends HoldComponent{

    /**
     * Instantiates a new Special hold component.
     *
     * @param connectorsMap the connectors map
     * @param path          the path
     * @param dumbComponent if it is a dumb component
     * @param size          the size
     * @param resourceMap   the resource map
     */
    public SpecialHoldComponent(Map<Side, Integer> connectorsMap, String path, boolean dumbComponent,
                                int size, Map<ResourceType, Integer> resourceMap) {
        super(connectorsMap, path, dumbComponent, size, resourceMap);
        this.flipped = false;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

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
