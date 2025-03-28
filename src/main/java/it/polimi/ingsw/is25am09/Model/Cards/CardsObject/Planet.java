package it.polimi.ingsw.is25am09.Model.Cards.CardsObject;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;

import java.util.Map;

public class Planet {
    public Map<ResourceType, Integer> resources;
    public Planet(Map<ResourceType, Integer> resources) {
        this.resources = resources;
    }

    public Map<ResourceType, Integer> getResourceMap() {
        return resources;
    }

    public void removeResources(ResourceType resourceType, int n) throws Exception{
        if (n < 0){
            throw new Exception("You can't remove negative resources");
        }
        if(resources.containsKey(resourceType) && resources.get(resourceType) >= n){
            resources.put(resourceType, resources.get(resourceType) - n);
        }
        else {
            throw new Exception("No more resources");
        }
    }

    public void addResources(ResourceType resourceType, int n) throws  Exception{
        if (n < 0){
            throw new Exception("You can't add negative resources");
        }
        if (!resources.containsKey(resourceType))
        {
            resources.put(resourceType, n);
        }
        else {
            resources.put(resourceType, resources.get(resourceType) + n);
        }
    }
}
