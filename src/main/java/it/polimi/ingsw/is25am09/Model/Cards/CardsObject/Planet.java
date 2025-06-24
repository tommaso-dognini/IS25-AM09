package it.polimi.ingsw.is25am09.Model.Cards.CardsObject;

import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;

import java.io.Serializable;
import java.util.Map;

/**
 * The type Planet.
 */
public class Planet implements Serializable {
    /**
     * The Resources.
     */
    public Map<ResourceType, Integer> resources;

    /**
     * Instantiates a new Planet.
     *
     * @param resources the resources
     */
    public Planet(Map<ResourceType, Integer> resources) {
        this.resources = resources;
    }

    /**
     * Gets resource map.
     *
     * @return the resource map
     */
    public Map<ResourceType, Integer> getResourceMap() {
        return resources;
    }

    /**
     * Remove resources.
     *
     * @param resourceType the resource type
     * @param n            the n
     * @throws Exception the exception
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
     * Add resources.
     *
     * @param resourceType the resource type
     * @param n            the n
     * @throws Exception the exception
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