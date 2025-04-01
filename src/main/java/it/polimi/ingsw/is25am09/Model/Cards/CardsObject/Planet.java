package it.polimi.ingsw.is25am09.Model.Cards.CardsObject;

import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;
import java.util.Map;

/**
 * The Planet class represents a planetary object that holds resources.
 * It provides methods to retrieve, add, and remove resources.
 *
 * Field:
 *   resources - A map linking ResourceType to its quantity.
 *
 * Methods:
 *   getResourceMap() - Retrieves the map of resources.
 *   removeResources(ResourceType resourceType, int n) - Removes a specified number of resources.
 *   addResources(ResourceType resourceType, int n) - Adds a specified number of resources.
 */
public class Planet {
    public Map<ResourceType, Integer> resources;

    /**
     * Constructs a Planet with the specified resources.
     *
     * @param resources Map of resource types and their quantities.
     */
    public Planet(Map<ResourceType, Integer> resources) {
        this.resources = resources;
    }

    /**
     * Returns the map of resources.
     *
     * @return Map of ResourceType to their quantities.
     */
    public Map<ResourceType, Integer> getResourceMap() {
        return resources;
    }

    /**
     * Removes a specified number of resources for the given resource type.
     *
     * @param resourceType The resource type to remove.
     * @param n The number of resources to remove.
     * @throws Exception If attempting to remove a negative number or if insufficient resources are available.
     */
    public void removeResources(ResourceType resourceType, int n) throws Exception {
        if (n < 0){
            throw new Exception("You can't remove negative resources");
        }
        if (resources.containsKey(resourceType) && resources.get(resourceType) >= n){
            resources.put(resourceType, resources.get(resourceType) - n);
        }
        else {
            throw new Exception("No more resources");
        }
    }

    /**
     * Adds a specified number of resources for the given resource type.
     *
     * @param resourceType The resource type to add.
     * @param n The number of resources to add.
     * @throws Exception If attempting to add a negative number.
     */
    public void addResources(ResourceType resourceType, int n) throws Exception {
        if (n < 0){
            throw new Exception("You can't add negative resources");
        }
        if (!resources.containsKey(resourceType)){
            resources.put(resourceType, n);
        }
        else {
            resources.put(resourceType, resources.get(resourceType) + n);
        }
    }
}